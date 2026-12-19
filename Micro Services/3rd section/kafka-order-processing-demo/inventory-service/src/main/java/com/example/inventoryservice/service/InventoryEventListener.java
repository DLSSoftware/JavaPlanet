package com.example.inventoryservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

// CONSUMER: listens to new orders
@Component
public class InventoryEventListener {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventListener.class);

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    public InventoryEventListener(InventoryService inventoryService, ObjectMapper objectMapper) {
        this.inventoryService = inventoryService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.topics.order-created}")
    public void onOrderCreated(String message) {
        Map<String, Object> event;
        try {
            event = objectMapper.readValue(message, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            // A broken message can never be processed, so it is skipped (otherwise it would block the partition)
            log.error("Invalid event skipped: {}", message, e);
            return;
        }
        log.info("Received {} for order {}", event.get("eventType"), event.get("orderId"));

        // Not inside the try block on purpose: if the processing fails, the exception goes back to Kafka,
        // which tries again, so the event is not lost.
        inventoryService.processOrder(event);
    }
}
