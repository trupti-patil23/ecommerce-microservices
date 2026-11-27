package com.inventoryservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.inventoryservice.dto.InventoryRequest;
import com.inventoryservice.dto.InventoryResponse;
import com.inventoryservice.service.InventoryService;

/** Local/admin endpoints to initialize and inspect stock. */
@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse initializeStock(@RequestBody InventoryRequest request) {
        return inventoryService.initializeStock(request);
    }

    @GetMapping("/{productId}")
    public InventoryResponse getStock(@PathVariable String productId) {
        return inventoryService.getStock(productId);
    }
}
