package com.productservice.service;

import com.productservice.dto.ProductRequestDTO;
import com.productservice.dto.ProductResponseDTO;
import com.productservice.exception.ProductNotFoundException;
import com.productservice.kafka.KafkaProducerService;
import com.productservice.mapper.ProductMapper;
import com.productservice.model.Product;
import com.productservice.repository.ProductRepository;
import com.productservice.event.ProductCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * =========================================================
 * ProductServiceImpl
 * =========================================================
 *
 * Business logic layer for Product APIs.
 *
 * RESPONSIBILITIES:
 * - Handle product operations
 * - Communicate with MongoDB repository
 * - Convert DTO ↔ Entity using Mapper
 * - Handle logging
 * - Throw custom exceptions
 * =========================================================
 */

@Service
public class ProductServiceImpl implements ProductService {

    /**
     * Logger object for application logging
     */
    private static final Logger logger =
            LoggerFactory.getLogger(ProductServiceImpl.class);

    /**
     * Repository dependency for MongoDB operations
     */
    private final ProductRepository repository;
    
    private final KafkaProducerService kafkaProducerService;

    /**
     * Constructor Injection
     * Spring injects ProductRepository bean automatically
     */
    public ProductServiceImpl(
            ProductRepository repository,
            KafkaProducerService kafkaProducerService) {

        this.repository = repository;
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * =====================================================
     * CREATE PRODUCT
     * =====================================================
     *
     * Creates new product in MongoDB.
     *
     * HTTP STATUS:
     * 201 CREATED
     */
    @Override
    public ProductResponseDTO createProduct(
            ProductRequestDTO productRequestDTO) {

        logger.info("CREATE PRODUCT request received");

        logger.debug("Product Request DTO: {}", productRequestDTO);

        /**
         * Convert DTO → Entity
         */
        Product product =
                ProductMapper.mapToProduct(productRequestDTO);

        /**
         * Save into MongoDB
         */
        Product savedProduct =
                repository.save(product);

        logger.info("Product created successfully with ID: {}",
                savedProduct.getId());
        
        // Create PRODUCT_CREATED Kafka event
        ProductCreatedEvent event = new ProductCreatedEvent(
                UUID.randomUUID().toString(),
                "PRODUCT_CREATED",
                savedProduct.getId(),
                savedProduct.getName()
        );

        // Publish event to Kafka
        kafkaProducerService.sendProductCreatedEvent(event);

        /**
         * Convert Entity → ResponseDTO
         */
        return ProductMapper.mapToResponseDTO(savedProduct);
    }

    /**
     * =====================================================
     * GET ALL PRODUCTS
     * =====================================================
     *
     * Fetch all products from MongoDB.
     *
     * HTTP STATUS:
     * 200 OK
     */
    @Override
    public List<ProductResponseDTO> getAllProducts() {

        logger.info("GET ALL PRODUCTS request received");

        List<Product> products = repository.findAll();

        logger.debug("Total products fetched: {}",
                products.size());

        /**
         * Convert Product List → ResponseDTO List
         */
        return products.stream()
                .map(ProductMapper::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * =====================================================
     * GET PRODUCT BY ID
     * =====================================================
     *
     * Fetch single product using ID.
     *
     * EXCEPTION:
     * Throws ProductNotFoundException
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     */
    @Override
    public ProductResponseDTO getProductById(String id) {

        logger.info("GET PRODUCT BY ID request received");

        logger.debug("Fetching product with ID: {}", id);

        Product product = repository.findById(id)
                .orElseThrow(() -> {

                    logger.error("Product not found with ID: {}", id);

                    return new ProductNotFoundException(
                            "Product not found with ID: " + id);
                });

        logger.info("Product fetched successfully");

        return ProductMapper.mapToResponseDTO(product);
    }

    /**
     * =====================================================
     * UPDATE PRODUCT
     * =====================================================
     *
     * Update existing product in MongoDB.
     *
     * EXCEPTION:
     * Throws ProductNotFoundException
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     */
    @Override
    public ProductResponseDTO updateProduct(
            String id,
            ProductRequestDTO productRequestDTO) {

        logger.info("UPDATE PRODUCT request received");

        logger.debug("Updating product with ID: {}", id);

        /**
         * Fetch existing product
         */
        Product existingProduct = repository.findById(id)
                .orElseThrow(() -> {

                    logger.error("Product not found with ID: {}", id);

                    return new ProductNotFoundException(
                            "Product not found with ID: " + id);
                });

        /**
         * Update fields from DTO
         */
        existingProduct.setName(productRequestDTO.getName());
        existingProduct.setDescription(
                productRequestDTO.getDescription());
        existingProduct.setPrice(productRequestDTO.getPrice());
        existingProduct.setCategory(
                productRequestDTO.getCategory());

        /**
         * Save updated product
         */
        Product updatedProduct =
                repository.save(existingProduct);

        logger.info("Product updated successfully");

        return ProductMapper.mapToResponseDTO(updatedProduct);
    }

    /**
     * =====================================================
     * DELETE PRODUCT
     * =====================================================
     *
     * Delete product using ID.
     *
     * EXCEPTION:
     * Throws ProductNotFoundException
     *
     * HTTP STATUS:
     * 200 OK
     * 404 NOT FOUND
     */
    @Override
    public void deleteProduct(String id) {

        logger.info("DELETE PRODUCT request received");

        logger.debug("Deleting product with ID: {}", id);

        Product existingProduct = repository.findById(id)
                .orElseThrow(() -> {

                    logger.error("Product not found with ID: {}", id);

                    return new ProductNotFoundException(
                            "Product not found with ID: " + id);
                });

        repository.delete(existingProduct);

        logger.info("Product deleted successfully with ID: {}", id);
    }
}