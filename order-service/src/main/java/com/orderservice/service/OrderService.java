
package com.orderservice.service;

import com.orderservice.client.ProductClient;
import com.orderservice.dto.OrderRequestDTO;
import com.orderservice.dto.OrderResponseDTO;
import com.orderservice.dto.ProductResponseDTO;
import com.orderservice.event.OrderCreatedEvent;
import com.orderservice.exception.ProductServiceException;
import com.orderservice.exception.ResourceNotFoundException;
import com.orderservice.kafka.KafkaProducerService;
import com.orderservice.model.Order;
import com.orderservice.repository.OrderRepository;
import feign.FeignException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

/**
 * Contains the order business logic.
 *
 * Retrieves authoritative product details from Product Service,
 * calculates the order total, saves the order in MongoDB,
 * and publishes an order-created event to Kafka.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final KafkaProducerService kafkaProducerService;

    // Constructor injection for all required dependencies.
    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            KafkaProducerService kafkaProducerService) {

        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Creates a new order for the authenticated customer.
     *
     * 1. Retrieves product details from Product Service.
     * 2. Calculates the total order price.
     * 3. Saves the order in MongoDB.
     * 4. Publishes OrderCreatedEvent to Kafka.
     *
     * @param request  contains product ID and quantity
     * @param username authenticated customer's username
     * @return created order details
     */
    public OrderResponseDTO createOrder(
            OrderRequestDTO request, String username) {

        ProductResponseDTO product;

        // Product Service is the source of truth for product name and price.
        try {
            product = productClient.getProductById(request.getProductId());

        } catch (FeignException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Product not found with ID: " + request.getProductId());

        } catch (FeignException exception) {
            throw new ProductServiceException(
                    "Could not retrieve product details from Product Service");
        }

        // Ensure Product Service returned the required product information.
        if (product == null || product.getPrice() == null
                || product.getId() == null) {

            throw new ProductServiceException(
                    "Product Service returned incomplete product details");
        }

        // Calculate total price using the current product price.
        BigDecimal totalPrice = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // Create an order and store a snapshot of product information.
        Order order = new Order();
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setUnitPrice(product.getPrice());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setCategory(product.getCategory());
        order.setStatus("PLACED");
        order.setUsername(username);
        order.setCreatedAt(Instant.now());

        // Save the order in MongoDB first.
        Order savedOrder = orderRepository.save(order);

        // Create an event representing the successfully created order.
        OrderCreatedEvent event = new OrderCreatedEvent(
        		 UUID.randomUUID().toString(),
                "ORDER_CREATED",
                savedOrder.getId(),
                savedOrder.getUsername(),
                savedOrder.getProductId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity(),
                savedOrder.getTotalPrice()
        );

        // Publish the event to Kafka for other services to consume.
        kafkaProducerService.sendOrderCreatedEvent(event);

        // Return the saved order details to the client.
        return OrderResponseDTO.from(savedOrder);
    }

    /**
     * Retrieves an order by ID.
     * Customers can only access their own orders.
     */
    public OrderResponseDTO getOrderById(
            String orderId, String username) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));

        // Prevent customers from accessing another customer's order.
        if (!order.getUsername().equals(username)) {
            throw new ResourceNotFoundException(
                    "Order not found with ID: " + orderId);
        }

        return OrderResponseDTO.from(order);
    }

    /**
     * Retrieves all orders belonging to the authenticated customer.
     */
    public List<OrderResponseDTO> getMyOrders(String username) {

        return orderRepository.findByUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(OrderResponseDTO::from)
                .toList();
    }
}
