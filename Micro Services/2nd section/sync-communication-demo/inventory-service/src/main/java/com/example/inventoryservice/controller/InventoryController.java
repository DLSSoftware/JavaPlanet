package com.example.inventoryservice.controller;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// The "client" request parameter selects the HTTP client used to call product-service:
//   restclient | webclient | feign   (default: feign)
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // POST /api/inventory?client=restclient
    @PostMapping
    public ResponseEntity<InventoryItem> createInventory(@RequestBody InventoryItem item,
                                                         @RequestParam(defaultValue = "feign") String client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createInventory(item, client));
    }

    // POST /api/inventory/products?client=webclient  (creates the product in product-service, then its stock)
    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> createProductWithStock(
            @RequestBody Map<String, Object> request,
            @RequestParam(defaultValue = "feign") String client) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createProductWithStock(request, client));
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

    // GET /api/inventory/{id}/details?client=feign
    @GetMapping("/{id}/details")
    public Map<String, Object> getInventoryWithProduct(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "feign") String client) {
        return inventoryService.getInventoryWithProduct(id, client);
    }

    // GET /api/inventory/with-products?client=webclient
    @GetMapping("/with-products")
    public List<Map<String, Object>> getAllInventoryWithProducts(
            @RequestParam(defaultValue = "feign") String client) {
        return inventoryService.getAllInventoryWithProducts(client);
    }

    // GET /api/inventory/{id}/compare  (same call with all three clients, with timing)
    @GetMapping("/{id}/compare")
    public Map<String, Object> compareClients(@PathVariable Long id) {
        return inventoryService.compareClients(id);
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
