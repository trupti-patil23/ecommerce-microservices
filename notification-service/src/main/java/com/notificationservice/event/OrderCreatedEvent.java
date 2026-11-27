
package com.notificationservice.event;

import java.math.BigDecimal;

/**
 * Represents an order-created event received from Order Service.
 *
 * This service maintains its own local event class instead of
 * depending on Order Service's Java classes.
 *
 * The JSON field names and data types must remain compatible
 * with the event published by Order Service.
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