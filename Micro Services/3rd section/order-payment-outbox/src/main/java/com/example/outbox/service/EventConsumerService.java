package com.example.outbox.service;

import com.example.outbox.entity.OutboxEvent;
import com.example.outbox.entity.ProcessedEvent;
import com.example.outbox.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Simulated downstream consumer (inventory / notification service).
// Brokers deliver at-least-once, so the consumer must be idempotent too.
@Service
public class EventConsumerService {

    private static final Logger log = LoggerFactory.getLogger(EventConsumerService.class);

    private final ProcessedEventRepository processedEventRepository;

    public EventConsumerService(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void handle(OutboxEvent event) {

        if (processedEventRepository.existsByEventId(event.getId())) {
            log.warn("DUPLICATE event {} ({}) ignored - already processed", event.getId(), event.getEventType());
            return;
        }

        switch (event.getEventType()) {
            case "OrderCreated" -> log.info("[Inventory Service] Reserving stock for {}", event.getPayload());
            case "PaymentCompleted" -> log.info("[Notification Service] Sending payment receipt for {}", event.getPayload());
            default -> log.info("[Consumer] Unknown event type {}", event.getEventType());
        }

        processedEventRepository.save(new ProcessedEvent(event.getId(), event.getEventType()));
    }
}
