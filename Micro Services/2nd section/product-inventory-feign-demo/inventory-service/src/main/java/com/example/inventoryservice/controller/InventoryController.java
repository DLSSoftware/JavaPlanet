package com.example.inventoryservice.controller;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // POST /api/inventory  (product is validated using Feign)
    @PostMapping
    public ResponseEntity<InventoryItem> createInventory(@RequestBody InventoryItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createInventory(item));
    }

    // POST /api/inventory/products  (creates the product through Feign, then its inventory)
    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> createProductWithStock(@RequestBody Map<String, Object> request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createProductWithStock(request));
    }

    // GET /api/inventory
    @GetMapping
    public List<InventoryItem> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    // GET /api/inventory/{id}
    @GetMapping("/{id}")
    public ResponseEntity<InventoryItem> getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/inventory/{id}/details  (inventory + product details using Feign)
    @GetMapping("/{id}/details")
    public Map<String, Object> getInventoryWithProduct(@PathVariable Long id) {
        return inventoryService.getInventoryWithProduct(id);
    }

    // GET /api/inventory/with-products  (all inventory + product details using Feign)
    @GetMapping("/with-products")
    public List<Map<String, Object>> getAllInventoryWithProducts() {
        return inventoryService.getAllInventoryWithProducts();
    }

    // PUT /api/inventory/{id}/add-stock?quantity=10
    @PutMapping("/{id}/add-stock")
    public InventoryItem addStock(@PathVariable Long id, @RequestParam int quantity) {
        return inventoryService.addStock(id, quantity);
    }

    // PUT /api/inventory/{id}/reduce-stock?quantity=5
    @PutMapping("/{id}/reduce-stock")
    public InventoryItem reduceStock(@PathVariable Long id, @RequestParam int quantity) {
        return inventoryService.reduceStock(id, quantity);
    }
}
