package com.inventoryservice.event;

import java.math.BigDecimal;

/**
 * Local representation of the event published by Order Service.
 * JSON field names and types must match across all consuming services.
 */
public record OrderCreatedEvent(
        String eventId,
        String eventType,
        String orderId,
        String username,
        String productId,
        String productName,
        int quantity,
        BigDecimal totalPrice
) {
}
