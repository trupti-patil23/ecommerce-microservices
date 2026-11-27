package com.orderservice.event;

import java.math.BigDecimal;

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