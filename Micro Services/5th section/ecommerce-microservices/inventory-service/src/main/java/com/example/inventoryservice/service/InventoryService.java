package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repository;

    public Inventory setStock(Inventory request) {
        Inventory inventory = repository.findByProductId(request.getProductId()).orElse(new Inventory());
        inventory.setProductId(request.getProductId());
        inventory.setQuantity(request.getQuantity());
        return repository.save(inventory);
    }

    public Inventory getByProductId(Long productId) {
        return repository.findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No inventory for product " + productId));
    }

    @Transactional
    public Inventory reserve(Long productId, int quantity) {
        Inventory inventory = getByProductId(productId);
        if (inventory.getQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Insufficient stock for product " + productId + " (available: " + inventory.getQuantity() + ")");
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        return repository.save(inventory);
    }

    @Transactional
    public Inventory release(Long productId, int quantity) {
        Inventory inventory = getByProductId(productId);
        inventory.setQuantity(inventory.getQuantity() + quantity);
        return repository.save(inventory);
    }
}
