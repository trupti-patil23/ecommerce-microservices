package com.inventoryservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.inventoryservice.event.OrderCreatedEvent;
import com.inventoryservice.service.InventoryService;

/** Independently consumes order-created events and updates stock. */
@Component
public class OrderCreatedEventListener {
    private static final Logger logger = LoggerFactory.getLogger(OrderCreatedEventListener.class);
    private final InventoryService inventoryService;

    public OrderCreatedEventListener(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(
    	topics = "${app.kafka.topics.order-created}",
    	groupId = "${app.kafka.groups.order-created}"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
        if (!"ORDER_CREATED".equals(event.eventType())) {
            logger.info("Ignoring unsupported event type: {}", event.eventType());
            return;
        }

        String result = inventoryService.processOrderCreatedEvent(event);
        logger.info("Inventory result: {} | Event ID: {} | Order ID: {} | Product ID: {}",
                result, event.eventId(), event.orderId(), event.productId());
    }
}
