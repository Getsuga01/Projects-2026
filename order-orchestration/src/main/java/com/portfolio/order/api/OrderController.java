package com.portfolio.order.api;

import com.portfolio.order.domain.OutboxEvent;
import com.portfolio.order.domain.OutboxEventRepository;
import com.portfolio.order.domain.Order;
import com.portfolio.order.domain.OrderRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Creates orders idempotently.
 *
 * <p>The order and its {@code OrderCreated} outbox event are saved in the same
 * transaction, so a failure rolls back both. Replaying the same {@code idempotency-key}
 * returns the existing order without creating a duplicate.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;

    public OrderController(OrderRepository orderRepository,
            OutboxEventRepository outboxEventRepository) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader("idempotency-key") String idempotencyKey,
            @RequestBody OrderRequest request) {

        Order existing = orderRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            // Idempotent replay: return the same order, no duplicate created.
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(existing));
        }

        BigDecimal total = request.getTotal() == null ? BigDecimal.ZERO : request.getTotal();
        Order order = new Order(UUID.randomUUID(), idempotencyKey, total);
        orderRepository.save(order);

        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID(),
                "Order",
                order.getId(),
                "OrderCreated",
                """
                {"orderId":"%s","idempotencyKey":"%s","total":"%s","status":"CREATED"}
                """.formatted(order.getId(), idempotencyKey, total));
        outboxEventRepository.save(event);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(order));
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setStatus(order.getStatus().name());
        response.setTotal(order.getTotal());
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }
}
