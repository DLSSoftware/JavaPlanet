package com.example.notificationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

// CONSUMER only: notification-service never calls another service. It just reacts to events.
// Both topics are also read by other services, because every consumer GROUP gets its own copy of each event.
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public NotificationEventListener(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.topics.order-created}")
    public void onOrderCreated(String message) {
        handle(message);
    }

    @KafkaListener(topics = "${app.topics.inventory-result}")
    public void onInventoryResult(String message) {
        handle(message);
    }

    private void handle(String message) {
        Map<String, Object> event;
        try {
            event = objectMapper.readValue(message, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            log.error("Invalid event skipped: {}", message, e);
            return;
        }
        log.info("Received {} for order {}", event.get("eventType"), event.get("orderId"));
        notificationService.handleEvent(event);
    }
}
