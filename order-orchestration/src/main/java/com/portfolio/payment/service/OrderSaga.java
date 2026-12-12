package com.portfolio.payment.service;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.order.domain.Order;
import com.portfolio.order.domain.OrderRepository;
import com.portfolio.payment.domain.Payment;
import com.portfolio.payment.domain.PaymentRepository;

/**
 * Orchestrates the order-to-payment saga.
 *
 * <p>Consumes {@link OrderCreated} events (from the order outbox via Kafka). On success
 * it publishes {@link PaymentCompleted} and marks the order PAID. On failure it publishes
 * {@link PaymentFailed} and compensates: the order is marked CANCELLED and inventory is
 * released.
 */
@Service
public class OrderSaga {

    private static final String PAYMENTS_COMPLETED_TOPIC = "payments.completed";
    private static final String PAYMENTS_FAILED_TOPIC = "payments.failed";

    private static final Logger log = LoggerFactory.getLogger(OrderSaga.class);

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderSaga(OrderRepository orderRepository,
                     PaymentRepository paymentRepository,
                     PaymentService paymentService,
                     InventoryClient inventoryClient,
                     KafkaTemplate<String, String> kafkaTemplate,
                     ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
        this.inventoryClient = inventoryClient;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Kafka listener entry point for {@code OrderCreated} events. Poison-pill messages
     * are logged and swallowed so a malformed payload never crashes the consumer.
     */
    @KafkaListener(topics = "orders.created", groupId = "order-orchestration")
    public void onOrderCreated(String payload) {
        try {
            OrderCreated event = objectMapper.readValue(payload, OrderCreated.class);
            handle(event);
        } catch (Exception ex) {
            log.error("Failed to process OrderCreated event: {}", payload, ex);
        }
    }

    /**
     * Orchestrates payment for a newly created order.
     *
     * <p>On success the order is marked PAID and {@link PaymentCompleted} is published.
     * On failure {@link PaymentFailed} is published and the order is compensated
     * (cancelled + inventory released).
     */
    @Transactional
    public void handle(OrderCreated event) {
        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown order " + event.orderId()));

        try {
            Payment payment = paymentService.charge(order.getId(), event.total());
            order.setStatus(Order.Status.PAID);
            orderRepository.save(order);
            String payload = objectMapper.writeValueAsString(
                    new PaymentCompleted(order.getId(), payment.getId()));
            kafkaTemplate.send(PAYMENTS_COMPLETED_TOPIC, order.getId().toString(), payload);
            log.info("Order {} paid via payment {}", order.getId(), payment.getId());
        } catch (Exception ex) {
            fail(order, ex.getMessage());
        }
    }

    /**
     * Compensation handler for {@link PaymentFailed}. Cancels the order, releases
     * inventory, and republishes PaymentFailed. Idempotent: an already cancelled order
     * is left as-is.
     */
    @Transactional
    public void handle(PaymentFailed event) {
        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown order " + event.orderId()));
        if (order.getStatus() == Order.Status.CANCELLED) {
            return; // already compensated
        }
        fail(order, event.reason());
    }

    private void fail(Order order, String reason) {
        order.setStatus(Order.Status.CANCELLED);
        orderRepository.save(order);
        if (inventoryClient != null) {
            inventoryClient.release(order.getId());
        }
        try {
            String payload = objectMapper.writeValueAsString(
                    new PaymentFailed(order.getId(), reason, null));
            kafkaTemplate.send(PAYMENTS_FAILED_TOPIC, order.getId().toString(), payload);
        } catch (Exception ex) {
            log.error("Failed to publish PaymentFailed for order {}", order.getId(), ex);
        }
        log.warn("Order {} cancelled due to payment failure: {}", order.getId(), reason);
    }
}
