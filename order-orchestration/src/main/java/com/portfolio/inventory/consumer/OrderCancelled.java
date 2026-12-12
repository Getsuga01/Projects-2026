package com.portfolio.inventory.consumer;

import java.util.UUID;

/**
 * Event published when an order is cancelled. Consumed by the inventory context to
 * release previously reserved stock.
 */
public record OrderCancelled(String eventId, UUID orderId, String sku, int quantity) {}