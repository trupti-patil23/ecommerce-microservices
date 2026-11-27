package com.inventoryservice.dto;

/** Request used to initialize or adjust stock for a product. */
public record InventoryRequest(String productId, String productName, int availableQuantity) {
}
