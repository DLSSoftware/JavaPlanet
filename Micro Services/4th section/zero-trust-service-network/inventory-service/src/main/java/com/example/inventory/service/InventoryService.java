package com.example.inventory.service;

import com.example.inventory.entity.InventoryItem;
import com.example.inventory.repository.InventoryItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryItemRepository repository;

    public InventoryService(InventoryItemRepository repository) {
        this.repository = repository;
    }

    public InventoryItem getBySku(String sku) {
        return repository.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown SKU: " + sku));
    }

    @Transactional
    public InventoryItem reserve(String sku, Integer quantity, String callerService) {
        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }
        InventoryItem item = getBySku(sku);
        if (item.getQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Insufficient stock for " + sku + ": available " + item.getQuantity());
        }
        item.setQuantity(item.getQuantity() - quantity);
        log.info("{} reserved {} x {} (remaining {})", callerService, quantity, sku, item.getQuantity());
        return repository.save(item);
    }
}
