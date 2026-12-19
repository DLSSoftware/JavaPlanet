package com.example.inventoryservice.controller;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.Reservation;
import com.example.inventoryservice.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // ---------- items ----------

    // POST /api/inventory/items
    @PostMapping("/items")
    public ResponseEntity<InventoryItem> createItem(@RequestBody InventoryItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createItem(item));
    }

    // GET /api/inventory/items
    @GetMapping("/items")
    public List<InventoryItem> getAllItems() {
        return inventoryService.getAllItems();
    }

    // GET /api/inventory/items/{id}
    @GetMapping("/items/{id}")
    public ResponseEntity<InventoryItem> getItemById(@PathVariable Long id) {
        return inventoryService.getItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------- saga steps ----------

    // POST /api/inventory/reservations   (saga step: reserve stock)
    @PostMapping("/reservations")
    public ResponseEntity<Map<String, Object>> reserve(@RequestBody Reservation reservation) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.reserve(reservation));
    }

    // POST /api/inventory/reservations/{orderId}/release   (compensation: give the stock back)
    @PostMapping("/reservations/{orderId}/release")
    public Reservation release(@PathVariable Long orderId) {
        return inventoryService.release(orderId);
    }

    // GET /api/inventory/reservations
    @GetMapping("/reservations")
    public List<Reservation> getAllReservations() {
        return inventoryService.getAllReservations();
    }

    // GET /api/inventory/reservations/{orderId}
    @GetMapping("/reservations/{orderId}")
    public ResponseEntity<Reservation> getReservation(@PathVariable Long orderId) {
        return inventoryService.getReservationByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------- test switch ----------

    // POST /api/inventory/failure-mode?releaseFails=true
    @PostMapping("/failure-mode")
    public Map<String, Object> setFailureMode(@RequestParam boolean releaseFails) {
        inventoryService.setReleaseFails(releaseFails);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("releaseFails", inventoryService.isReleaseFails());
        return response;
    }
}
