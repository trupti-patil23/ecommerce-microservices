package com.inventoryservice.dto;

/** Public response that does not expose internal processed event IDs. */
public record InventoryResponse(String productId, String productName, int availableQuantity) {
}
