package com.inventoryservice.model;

import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Stores available stock for one product.
 * Processed event IDs make repeated delivery safe in this learning project.
 */
@Document(collection = "inventory")
public class Inventory {
    @Id
    private String productId;
    private String productName;
    private int availableQuantity;
    private Set<String> processedEventIds = new HashSet<>();

    public Inventory() {
    }

    public Inventory(String productId, String productName, int availableQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.availableQuantity = availableQuantity;
        this.processedEventIds = new HashSet<>();
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public Set<String> getProcessedEventIds() { return processedEventIds; }
    public void setProcessedEventIds(Set<String> processedEventIds) { this.processedEventIds = processedEventIds; }
}
