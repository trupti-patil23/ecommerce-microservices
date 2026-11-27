package com.productservice.mapper;

import com.productservice.dto.ProductRequestDTO;
import com.productservice.dto.ProductResponseDTO;
import com.productservice.model.Product;

/**
 * =========================================================
 * Added ProductMapper to convert: DTO ↔ Entity(Document)
 *
 * BENEFITS:
 * ---------------------------------------------------------
 * - Clean separation
 * - Centralized conversion logic
 * - Easier maintenance
 * =========================================================
 */

public class ProductMapper {

    /**
     * Convert RequestDTO → Product Entity
     */
    public static Product mapToProduct(ProductRequestDTO dto) {

        Product product = new Product();

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());

        return product;
    }

    /**
     * Convert Product Entity → ResponseDTO
     */
    public static ProductResponseDTO mapToResponseDTO(Product product) {

        ProductResponseDTO dto =
                new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());

        return dto;
    }
}