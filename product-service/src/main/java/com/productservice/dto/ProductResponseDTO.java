package com.productservice.dto;

import java.math.BigDecimal;

/**
 * Added ProductResponseDTO for sending API responses to client.
 *
 * BENEFITS: 
 * - Hide internal fields 
 * - Control API response structure 
 * - Improve security ,Better maintainability 
 */

public class ProductResponseDTO {

	/**
	 * Product ID
	 */
	private String id;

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

	public ProductResponseDTO() {
	}

	public ProductResponseDTO(String id, String name, String description, BigDecimal price, String category) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.price = price;
		this.category = category;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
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
