package com.orderservice.controller;

import com.orderservice.dto.OrderRequestDTO;
import com.orderservice.dto.OrderResponseDTO;
import com.orderservice.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for placing and viewing the authenticated user's orders.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * POST /orders
     * Body contains productId and quantity; the username comes from the JWT.
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(
            @Valid @RequestBody OrderRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        OrderResponseDTO createdOrder =
                orderService.createOrder(request, jwt.getSubject());

        return ResponseEntity
                .created(URI.create("/orders/" + createdOrder.getId()))
                .body(createdOrder);
    }

    /**
     * GET /orders/{id}
     * Returns the order only when it belongs to the authenticated user.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                orderService.getOrderById(id, jwt.getSubject()));
    }

    /**
     * GET /orders/my-orders
     * Lists orders belonging to the authenticated user.
     */
    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(orderService.getMyOrders(jwt.getSubject()));
    }
}
