package com.productservice.controller;

import com.productservice.dto.ProductRequestDTO;
import com.productservice.dto.ProductResponseDTO;
import com.productservice.service.ProductService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * =========================================================
 * ProductController
 * =========================================================
 *
 * REST Controller for handling Product APIs.
 *
 * RESPONSIBILITIES:
 * - Handle HTTP requests
 * - Call Service layer
 * - Return API responses
 * - Log API activity
 * =========================================================
 */

@RestController
@RequestMapping("/products")
public class ProductController {

    /**
     * Logger object used for debugging and tracing API flow
     */
    private static final Logger logger =
            LoggerFactory.getLogger(ProductController.class);

    /**
     * Service layer dependency
     */
    private final ProductService service;

    /**
     * Constructor Injection
     * Spring automatically injects ProductService bean
     */
    public ProductController(ProductService service) {
        this.service = service;
    }

    /**
     * =====================================================
     * CREATE PRODUCT API
     * =====================================================
     *
     * API: POST /products
     *
     * PURPOSE: Creates a new product in MongoDB.
     *
     * REQUEST:Accepts ProductRequestDTO as request body.
     *
     * RESPONSE: Returns ProductResponseDTO with created product details.
     *
     * HTTP STATUS:
     * 201 CREATED
     * =====================================================
     */
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @RequestBody ProductRequestDTO productRequestDTO) {

        logger.info("CREATE PRODUCT API called");

        ProductResponseDTO createdProduct =
                service.createProduct(productRequestDTO);

        logger.info("Product created successfully with ID: {}",
                createdProduct.getId());

        return new ResponseEntity<>(
                createdProduct,
                HttpStatus.CREATED
        );
    }

    /**
     * =====================================================
     * GET ALL PRODUCTS API
     * =====================================================
     *
     * API: GET /products
     *
     * PURPOSE:Fetch all products from MongoDB collection.
     *
     * RESPONSE: Returns list of ProductResponseDTO.
     *
     * HTTP STATUS: 200 OK
     * =====================================================
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>>
    getAllProducts() {

        logger.info("GET ALL PRODUCTS API called");

        List<ProductResponseDTO> products =
                service.getAllProducts();

        logger.debug("Total products fetched: {}",
                products.size());

        return new ResponseEntity<>(
                products,
                HttpStatus.OK
        );
    }

    /**
     * =====================================================
     * GET PRODUCT BY ID API
     * =====================================================
     *
     * API: GET /products/{id}
     *
     * PURPOSE:Fetch a single product using Product ID.
     *
     * PATH VARIABLE: id -> MongoDB document ID
     *
     * RESPONSE: Returns ProductResponseDTO object.
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     * =====================================================
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(
            @PathVariable String id) {

        logger.info("GET PRODUCT BY ID API called");

        logger.debug("Fetching product with ID: {}", id);

        ProductResponseDTO product =
                service.getProductById(id);

        return new ResponseEntity<>(
                product,
                HttpStatus.OK
        );
    }

    /**
     * =====================================================
     * UPDATE PRODUCT API
     * =====================================================
     *
     * API: PUT /products/{id}
     *
     * PURPOSE: Update existing product details in MongoDB.
     *
     * REQUEST: Accepts updated ProductRequestDTO object.
     *
     * RESPONSE:Returns updated ProductResponseDTO.
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     * =====================================================
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable String id,
            @RequestBody ProductRequestDTO productRequestDTO) {

        logger.info("UPDATE PRODUCT API called");

        logger.debug("Updating product with ID: {}", id);

        ProductResponseDTO updatedProduct =
                service.updateProduct(id, productRequestDTO);

        logger.info("Product updated successfully");

        return new ResponseEntity<>(
                updatedProduct,
                HttpStatus.OK
        );
    }

    /**
     * =====================================================
     * DELETE PRODUCT API
     * =====================================================
     *
     * API:DELETE /products/{id}
     *
     * PURPOSE:Delete product from MongoDB using Product ID.
     *
     * RESPONSE: Returns success message after deletion.
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     * =====================================================
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable String id) {

        logger.info("DELETE PRODUCT API called");

        logger.debug("Deleting product with ID: {}", id);

        service.deleteProduct(id);

        logger.info("Product deleted successfully");

        return new ResponseEntity<>(
                "Product deleted successfully with ID: " + id,
                HttpStatus.OK
        );
    }
}