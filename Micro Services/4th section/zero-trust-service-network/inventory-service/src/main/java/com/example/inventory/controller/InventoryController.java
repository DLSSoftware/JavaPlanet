package com.example.inventory.controller;

import com.example.inventory.entity.InventoryItem;
import com.example.inventory.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Internal API: reachable only over mutual TLS, and only by allow-listed services
@RestController
@RequestMapping("/internal")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Shows which identity the server read from the client certificate
    @GetMapping("/whoami")
    public Map<String, String> whoami(@RequestAttribute("clientName") String clientName) {
        return Map.of("service", "inventory-service", "authenticatedCaller", clientName);
    }

    @GetMapping("/inventory/{sku}")
    public InventoryItem getItem(@PathVariable String sku) {
        return inventoryService.getBySku(sku);
    }

    @PostMapping("/inventory/{sku}/reserve")
    public InventoryItem reserve(@PathVariable String sku,
                                 @RequestBody Map<String, Integer> body,
                                 @RequestAttribute("clientName") String clientName) {
        return inventoryService.reserve(sku, body.get("quantity"), clientName);
    }
}
