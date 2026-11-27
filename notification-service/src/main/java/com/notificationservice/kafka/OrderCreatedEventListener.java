
package com.notificationservice.kafka;

import com.notificationservice.event.OrderCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listens for ORDER_CREATED events published by Order Service.
 *
 * Notification Service independently consumes these events
 * using its own Kafka consumer group.
 */
@Component
public class OrderCreatedEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderCreatedEventListener.class);

    /**
     * Consumes order-created events from Kafka.
     *
     * Spring Kafka deserializes the JSON payload into the local
     * OrderCreatedEvent class using the configured type mapping.
     */
    @KafkaListener(
            topics = "${app.kafka.topics.order-created}", 
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        // Ignore events that are not intended for this listener.
        if (!"ORDER_CREATED".equals(event.eventType())) {
            logger.info(
                    "Ignoring unsupported event type: {}",
                    event.eventType()
            );
            return;
        }

        logger.info(
                "Successfully consumed ORDER_CREATED event. Event ID: {}, Order ID: {}",
                event.eventId(),
                event.orderId()
        );

        // Simulate an order confirmation notification.
        // A real email or SMS provider can be integrated here later.
        logger.info(
                "ORDER CONFIRMATION | To: {} | Order ID: {} | Product: {} | Quantity: {} | Total: {}",
                event.username(),
                event.orderId(),
                event.productName(),
                event.quantity(),
                event.totalPrice()
        );
    }
}
