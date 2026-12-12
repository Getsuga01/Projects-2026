package com.portfolio.inventory.consumer;

import java.util.UUID;

/**
 * Event published when an order is created. Consumed by the inventory context to
 * reserve stock for the ordered SKU.
 *
 * <p>Note: This is a separate event from the payment context's {@code OrderCreated}
 * because it carries inventory-specific fields (sku, quantity) rather than payment
 * fields (total, idempotencyKey).
 */
public record OrderCreated(String eventId, UUID orderId, String sku, int quantity) {}