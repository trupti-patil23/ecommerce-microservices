package com.productservice.dto;

import java.math.BigDecimal;

/**
 * =========================================================
 * ProductRequestDTO
 * =========================================================
 *
 * PURPOSE:
 * ---------------------------------------------------------
 * Used for incoming API requests.
 *
 * WHY DTO?
 * ---------------------------------------------------------
 * - Prevent exposing internal entity structure
 * - Validation support
 * - Loose coupling
 * - Better API design
 *
 * USED IN:
 * ---------------------------------------------------------
 * - Create Product API
 * - Update Product API
 * =========================================================
 */

public class ProductRequestDTO {

    /**
     * Product name
     */
    private String name;

    /**
     * Product description
     */
    private String description;

    /**
     * Product price
     */
    private BigDecimal price;

    /**
     * Product category
     */
    private String category;

    public ProductRequestDTO() {
    }

    public ProductRequestDTO(String name,
                             String description,
                             BigDecimal price,
                             String category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}