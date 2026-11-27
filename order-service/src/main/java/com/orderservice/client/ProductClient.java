package com.orderservice.client;

import com.orderservice.config.FeignClientConfig;
import com.orderservice.dto.ProductResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Calls the existing Product Service through Eureka service discovery.
 * The service ID must match spring.application.name in Product Service.
 */
@FeignClient(
        name = "product-service",
        path = "/products",
        configuration = FeignClientConfig.class
)
public interface ProductClient {

    @GetMapping("/{id}")
    ProductResponseDTO getProductById(@PathVariable("id") String id);
}
