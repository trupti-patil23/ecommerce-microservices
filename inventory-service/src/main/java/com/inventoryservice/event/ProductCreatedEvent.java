package com.inventoryservice.event;

/**
 * Represents a product-created event received from Product Service.
 *
 * This is the Inventory Service's local representation of the event.
 */
public record ProductCreatedEvent(
        String eventId,
        String eventType,
        String productId,
        String productName
) {
}