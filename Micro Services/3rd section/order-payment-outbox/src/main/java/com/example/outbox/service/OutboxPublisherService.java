package com.example.outbox.service;

import com.example.outbox.entity.OutboxEvent;
import com.example.outbox.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// The "message relay": reads NEW rows from the outbox table and sends them to the broker.
// In a real system the broker is Kafka / RabbitMQ; here the broker is simulated by EventConsumerService.
@Service
public class OutboxPublisherService {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisherService.class);

    private final OutboxEventRepository outboxEventRepository;
    private final EventConsumerService eventConsumerService;

    public OutboxPublisherService(OutboxEventRepository outboxEventRepository,
                                  EventConsumerService eventConsumerService) {
        this.outboxEventRepository = outboxEventRepository;
        this.eventConsumerService = eventConsumerService;
    }

    // Runs every 5 seconds
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = outboxEventRepository.findByStatusOrderByIdAsc("NEW");
        if (pending.isEmpty()) {
            return;
        }
        log.info("Outbox relay found {} pending event(s)", pending.size());
        for (OutboxEvent event : pending) {
            log.info("PUBLISHING event {} ({}) to broker", event.getId(), event.getEventType());
            eventConsumerService.handle(event);
            event.setStatus("PUBLISHED");
            event.setPublishedAt(LocalDateTime.now());
            outboxEventRepository.save(event);
        }
    }

    // Sends an already published event again, to simulate the broker's at-least-once delivery
    @Transactional
    public void replay(Long eventId) {
        OutboxEvent event = outboxEventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + eventId));
        log.info("REPLAYING event {} ({}) to broker", event.getId(), event.getEventType());
        eventConsumerService.handle(event);
    }

    public List<OutboxEvent> findAll() {
        return outboxEventRepository.findAll();
    }
}
