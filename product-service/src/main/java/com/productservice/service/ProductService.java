package com.productservice.service;

import com.productservice.dto.ProductRequestDTO;
import com.productservice.dto.ProductResponseDTO;
import com.productservice.model.Product;

import java.util.List;

/**
 * ========================================================= ProductService
 * Interface =========================================================
 *
 * This defines all business operations for Product module.
 *
 * WHY INTERFACE? --------------------------------------------------------- -
 * Follows SOLID principles (Dependency Inversion) - Loose coupling between
 * controller and implementation
 *
 * FLOW: Controller → Service Interface → Service Implementation
 * =========================================================
 */

public interface ProductService {

	/**
	 * Create a new product in MongoDB
	 */
	ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO);

	/**
	 * Get all products from database
	 */
	List<ProductResponseDTO> getAllProducts();

	/**
	 * Get product by ID
	 */
	ProductResponseDTO getProductById(String id);

	/**
	 * Update existing product
	 */
	ProductResponseDTO updateProduct(String id, ProductRequestDTO productRequestDTO);

	/**
	 * Delete product by ID
	 */
	void deleteProduct(String id);
}
