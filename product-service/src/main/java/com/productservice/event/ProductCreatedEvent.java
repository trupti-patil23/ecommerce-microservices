package com.productservice.event;

public record ProductCreatedEvent(
        String eventId,
        String eventType,
        String productId,
        String productName
) {
}