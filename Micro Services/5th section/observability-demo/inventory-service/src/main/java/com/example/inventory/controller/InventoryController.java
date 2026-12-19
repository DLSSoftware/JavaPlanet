package com.example.inventory.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    @GetMapping("/{item}")
    public Map<String, Object> getStock(@PathVariable String item) throws InterruptedException {
        log.info("Checking stock for {}", item);
        Thread.sleep(ThreadLocalRandom.current().nextLong(100, 400)); // simulate work

        Map<String, Object> stock = new LinkedHashMap<>();
        stock.put("item", item);
        stock.put("quantity", 42);
        stock.put("warehouse", "HYD-01");
        return stock;
    }
}
