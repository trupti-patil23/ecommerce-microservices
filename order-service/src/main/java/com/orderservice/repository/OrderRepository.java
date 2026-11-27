package com.orderservice.repository;

import com.orderservice.model.Order;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB generates the query implementation automatically.
 */
public interface OrderRepository extends MongoRepository<Order, String> {

    List<Order> findByUsernameOrderByCreatedAtDesc(String username);
}
