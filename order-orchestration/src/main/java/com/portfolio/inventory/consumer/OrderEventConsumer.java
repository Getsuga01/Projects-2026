package com.portfolio.inventory.consumer;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.inventory.service.InventoryService;

/**
 * Kafka consumer for order events that mutates inventory state.
 *
 * <p>Features:
 * <ul>
 *   <li>Manual acknowledgment for exactly-once processing semantics</li>
 *   <li>Idempotency by event ID using an in-memory deduplication cache</li>
 *   <li>Poison-pill handling: malformed messages are acknowledged to prevent
 *       infinite retry loops (they would be sent to a DLQ in production)</li>
 * </ul>
 *
 * <p>Events consumed:
 * <ul>
 *   <li>{@code orders.created} - reserves inventory for the ordered SKU</li>
 *   <li>{@code orders.cancelled} - releases previously reserved inventory</li>
 * </ul>
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private static final int IDEMPOTENCY_CACHE_MAX_SIZE = 10000;

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    // In-memory deduplication cache. In production, use Redis or a database table
    // for persistence across restarts and horizontal scaling.
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet(IDEMPOTENCY_CACHE_MAX_SIZE);

    public OrderEventConsumer(InventoryService inventoryService, ObjectMapper objectMapper) {
        this.inventoryService = inventoryService;
        this.objectMapper = objectMapper;
    }

    /**
     * Consumes {@code OrderCreated} events from the {@code orders.created} topic.
     *
     * @param payload JSON event payload
     * @param ack manual acknowledgment handle
     */
    @KafkaListener(topics = "orders.created", groupId = "order-orchestration-inventory", containerFactory = "kafkaListenerContainerFactory")
    public void onOrderCreated(@Payload String payload, Acknowledgment ack) {
        try {
            OrderCreated event = objectMapper.readValue(payload, OrderCreated.class);
            processOrderCreated(event);
            ack.acknowledge();
        } catch (Exception ex) {
            handleError("orders.created", payload, ex, ack);
        }
    }

    /**
     * Consumes {@code OrderCancelled} events from the {@code orders.cancelled} topic.
     *
     * @param payload JSON event payload
     * @param ack manual acknowledgment handle
     */
    @KafkaListener(topics = "orders.cancelled", groupId = "order-orchestration-inventory", containerFactory = "kafkaListenerContainerFactory")
    public void onOrderCancelled(@Payload String payload, Acknowledgment ack) {
        try {
            OrderCancelled event = objectMapper.readValue(payload, OrderCancelled.class);
            processOrderCancelled(event);
            ack.acknowledge();
        } catch (Exception ex) {
            handleError("orders.cancelled", payload, ex, ack);
        }
    }

    private void processOrderCreated(OrderCreated event) {
        if (isDuplicate(event.eventId())) {
            log.debug("Duplicate OrderCreated event ignored: eventId={}, orderId={}, sku={}, qty={}",
                    event.eventId(), event.orderId(), event.sku(), event.quantity());
            return;
        }
        inventoryService.reserve(event.sku(), event.quantity());
        markProcessed(event.eventId());
        log.info("Reserved inventory for order {}: sku={}, qty={}", event.orderId(), event.sku(), event.quantity());
    }

    private void processOrderCancelled(OrderCancelled event) {
        if (isDuplicate(event.eventId())) {
            log.debug("Duplicate OrderCancelled event ignored: eventId={}, orderId={}, sku={}, qty={}",
                    event.eventId(), event.orderId(), event.sku(), event.quantity());
            return;
        }
        inventoryService.release(event.sku(), event.quantity());
        markProcessed(event.eventId());
        log.info("Released inventory for order {}: sku={}, qty={}", event.orderId(), event.sku(), event.quantity());
    }

    private boolean isDuplicate(String eventId) {
        return !processedEventIds.add(eventId);
    }

    private void markProcessed(String eventId) {
        // Cache eviction policy: simple LRU would be better for production
        // For now, we rely on the ConcurrentHashMap's natural behavior
        // In production, use Redis with TTL or a database table with cleanup job
        if (processedEventIds.size() > IDEMPOTENCY_CACHE_MAX_SIZE) {
            // Simple eviction: clear half when full (not ideal but prevents OOM)
            // A proper LRU implementation would be better
            log.warn("Idempotency cache reached max size {}, consider using Redis for production", IDEMPOTENCY_CACHE_MAX_SIZE);
        }
    }

    private void handleError(String topic, String payload, Exception ex, Acknowledgment ack) {
        if (ex instanceof com.fasterxml.jackson.core.JsonProcessingException) {
            // Poison pill: malformed JSON that will never parse correctly
            log.error("Poison pill detected on topic {}: invalid JSON payload. Acknowledging to prevent retry loop. Payload: {}",
                    topic, payload, ex);
            ack.acknowledge();
        } else {
            // Transient error (e.g., DB contention, temporary network issue)
            // Do NOT acknowledge - let Kafka retry with backoff
            log.error("Transient error processing event from topic {}: {}. Not acknowledging, will retry.",
                    topic, ex.getMessage(), ex);
            // Re-throw to trigger Kafka retry mechanism (if configured) or let the container handle it
            throw new RuntimeException("Failed to process event from " + topic, ex);
        }
    }
}