package com.inventoryservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.inventoryservice.event.ProductCreatedEvent;
import com.inventoryservice.service.InventoryService;


/**
 * Listens for product-created events published by Product Service.
 *
 * When a new product is created, this listener asks Inventory Service
 * to initialize an inventory record for that product.
 */
@Component
public class ProductCreatedEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(ProductCreatedEventListener.class);

    private final InventoryService inventoryService;

    public ProductCreatedEventListener(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Consumes PRODUCT_CREATED events from Kafka.
     *
     * The consumer group allows Inventory Service instances to share
     * the workload without processing the same partition independently.
     */
    @KafkaListener(
            topics = "${app.kafka.topics.product-created}",
            groupId = "${app.kafka.groups.product-created}"
    )
    public void consumeProductCreatedEvent(ProductCreatedEvent event) {

        // Ignore events that are not intended for this listener.
        if (!"PRODUCT_CREATED".equals(event.eventType())) {
            logger.info("Ignoring unsupported event type: {}", event.eventType());
            return;
        }

        logger.info(
                "Received PRODUCT_CREATED event. Event ID: {}, Product ID: {}",
                event.eventId(),
                event.productId()
        );

        // Create an inventory record for the newly created product.
        inventoryService.initializeInventory(event); 

        logger.info(
                "Inventory initialization completed. Product ID: {}",
                event.productId()
        );
    }
}