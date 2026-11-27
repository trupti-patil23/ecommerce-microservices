
package com.inventoryservice.service;

import java.util.HashSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.inventoryservice.dto.InventoryRequest;
import com.inventoryservice.dto.InventoryResponse;
import com.inventoryservice.event.OrderCreatedEvent;
import com.inventoryservice.event.ProductCreatedEvent;
import com.inventoryservice.model.Inventory;
import com.inventoryservice.repository.InventoryRepository;

/**
 * Implements inventory initialization, stock lookup,
 * and order-event processing. 
 */
@Service
public class InventoryServiceImpl implements InventoryService {

    private static final Logger logger =
            LoggerFactory.getLogger(InventoryServiceImpl.class);

    private final InventoryRepository inventoryRepository;
    private final MongoTemplate mongoTemplate;

    public InventoryServiceImpl(
            InventoryRepository inventoryRepository,
            MongoTemplate mongoTemplate) {

        this.inventoryRepository = inventoryRepository;
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Manually initializes or updates stock for a product.
     */
    @Override
    public InventoryResponse initializeStock(InventoryRequest request) {

        if (request.productId() == null || request.productId().isBlank()) {
            throw new IllegalArgumentException("productId is required");
        }

        if (request.availableQuantity() < 0) {
            throw new IllegalArgumentException(
                    "availableQuantity cannot be negative");
        }

        Inventory inventory = inventoryRepository.findById(request.productId())
                .orElseGet(() -> new Inventory(
                        request.productId(),
                        request.productName(),
                        request.availableQuantity()));

        inventory.setProductName(request.productName());
        inventory.setAvailableQuantity(request.availableQuantity());

        if (inventory.getProcessedEventIds() == null) {
            inventory.setProcessedEventIds(new HashSet<>());
        }

        return toResponse(inventoryRepository.save(inventory));
    }

    /**
     * Retrieves the current stock for a product.
     */
    @Override
    public InventoryResponse getStock(String productId) {

        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + productId));

        return toResponse(inventory);
    }

    /**
     * Automatically initializes inventory when Product Service
     * publishes a PRODUCT_CREATED event.
     *
     * Uses MongoDB upsert with $setOnInsert so duplicate Kafka
     * deliveries cannot reset an existing stock quantity.
     */
    @Override
    public void initializeInventory(ProductCreatedEvent event) {

        if (event.productId() == null || event.productId().isBlank()) {
            throw new IllegalArgumentException("productId is required");
        }

        if (event.productName() == null || event.productName().isBlank()) {
            throw new IllegalArgumentException("productName is required");
        }

        Query query = new Query(
                Criteria.where("_id").is(event.productId()));

        Update update = new Update()
                .setOnInsert("productName", event.productName())
                .setOnInsert("availableQuantity", 0)
                .setOnInsert("processedEventIds", new HashSet<>());

        // Insert only when the product's inventory record does not exist.
        mongoTemplate.upsert(query, update, Inventory.class);

        logger.info(
                "Inventory initialized if new. Product ID: {}, Product Name: {}",
                event.productId(),
                event.productName());
    }

    /**
     * Processes an ORDER_CREATED event and deducts stock.
     *
     * The event ID check and stock deduction happen in one atomic
     * MongoDB document update to prevent duplicate deductions.
     */
    @Override
    public String processOrderCreatedEvent(OrderCreatedEvent event) {

        if (event.eventId() == null || event.eventId().isBlank()) {
            throw new IllegalArgumentException(
                    "eventId is required for idempotent processing");
        }

        if (event.quantity() <= 0) {
            throw new IllegalArgumentException(
                    "Order quantity must be greater than zero");
        }

        Query query = new Query(
                Criteria.where("_id").is(event.productId())
                        .and("availableQuantity").gte(event.quantity())
                        .and("processedEventIds").ne(event.eventId()));

        Update update = new Update()
                .inc("availableQuantity", -event.quantity())
                .addToSet("processedEventIds", event.eventId());

        Inventory updated = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Inventory.class);

        if (updated != null) {
            return "PROCESSED";
        }

        // Determine why the atomic update did not match.
        Inventory current = inventoryRepository.findById(event.productId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + event.productId()));

        // The same event was already processed.
        if (current.getProcessedEventIds() != null
                && current.getProcessedEventIds().contains(event.eventId())) {
            return "DUPLICATE";
        }

        // Reject the order if sufficient stock is unavailable.
        if (current.getAvailableQuantity() < event.quantity()) {
            throw new IllegalStateException(
                    "Insufficient stock for product: " + event.productId());
        }

        // A concurrent change prevented the update; allow retry handling.
        throw new IllegalStateException(
                "Could not update inventory; retry event processing");
    }

    /**
     * Converts the Inventory MongoDB document into an API response DTO.
     */
    private InventoryResponse toResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getProductName(),
                inventory.getAvailableQuantity());
    }
}
