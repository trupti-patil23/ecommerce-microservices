package com.inventoryservice.service;

import com.inventoryservice.dto.InventoryRequest; 
import com.inventoryservice.dto.InventoryResponse;
import com.inventoryservice.event.OrderCreatedEvent;
import com.inventoryservice.event.ProductCreatedEvent;

/**
 * Defines inventory operations supported by Inventory Service.
 */
public interface InventoryService {

    // Manually initialize or update stock for a product.
    InventoryResponse initializeStock(InventoryRequest request);

    // Retrieve the current stock for a product.
    InventoryResponse getStock(String productId);

    // Initialize inventory automatically when a new product is created.
    void initializeInventory(ProductCreatedEvent event);

    // Process an order-created event and deduct the requested stock.
    String processOrderCreatedEvent(OrderCreatedEvent event);
}