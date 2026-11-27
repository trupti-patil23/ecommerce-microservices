package com.productservice.repository;

import com.productservice.model.Product;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * =========================================================
 * ProductRepository
 * =========================================================
 *
 * PURPOSE:
 * ---------------------------------------------------------
 * Repository layer responsible for interacting with MongoDB.
 *
 * RESPONSIBILITIES:
 * ---------------------------------------------------------
 * - Perform database operations
 * - Fetch/save/update/delete Product documents
 * - Provide abstraction over database layer
 *
 * Spring Data MongoDB automatically provides:
 * - save()
 * - findById()
 * - findAll()
 * - delete()
 * - existsById()
 * and many more.
 * =========================================================
 */

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     *CUSTOM QUERY METHOD: Fetch products using category.
     *
     */
    List<Product> findByCategory(String category);

    /**
     * CUSTOM QUERY METHOD: Fetch products using product name.
     */
    List<Product> findByName(String name);
}
