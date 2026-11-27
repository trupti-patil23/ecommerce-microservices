package com.inventoryservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.inventoryservice.model.Inventory;

public interface InventoryRepository extends MongoRepository<Inventory, String> {
}
