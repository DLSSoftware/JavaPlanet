package com.example.inventoryservice.controller;

import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @PostMapping
    public Inventory setStock(@RequestBody Inventory inventory) {
        return service.setStock(inventory);
    }

    @GetMapping("/{productId}")
    public Inventory getStock(@PathVariable Long productId) {
        return service.getByProductId(productId);
    }

    @PutMapping("/{productId}/reserve")
    public Inventory reserve(@PathVariable Long productId, @RequestParam int quantity) {
        return service.reserve(productId, quantity);
    }

    @PutMapping("/{productId}/release")
    public Inventory release(@PathVariable Long productId, @RequestParam int quantity) {
        return service.release(productId, quantity);
    }
}
