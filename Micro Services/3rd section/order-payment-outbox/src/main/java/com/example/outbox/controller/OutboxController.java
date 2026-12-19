package com.example.outbox.controller;

import com.example.outbox.entity.OutboxEvent;
import com.example.outbox.service.OutboxPublisherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbox")
public class OutboxController {

    private final OutboxPublisherService outboxPublisherService;

    public OutboxController(OutboxPublisherService outboxPublisherService) {
        this.outboxPublisherService = outboxPublisherService;
    }

    @GetMapping
    public List<OutboxEvent> getAllEvents() {
        return outboxPublisherService.findAll();
    }

    @PostMapping("/{id}/replay")
    public ResponseEntity<String> replay(@PathVariable Long id) {
        outboxPublisherService.replay(id);
        return ResponseEntity.ok("Event " + id + " delivered again - check the console log");
    }
}
