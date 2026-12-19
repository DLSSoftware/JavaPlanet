package com.example.supportchatbot.controller;

import com.example.supportchatbot.entity.Ticket;
import com.example.supportchatbot.service.SupportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    // ChatModel API demo
    @PostMapping("/chatmodel")
    public Map<String, Object> chatModel(@RequestBody Map<String, String> request) {
        return supportService.askWithChatModel(request.get("message"));
    }

    // ChatClient API demo
    @PostMapping("/chatclient")
    public Map<String, Object> chatClient(@RequestBody Map<String, String> request) {
        return supportService.askWithChatClient(
                request.getOrDefault("customerName", "Customer"), request.get("message"));
    }

    // ChatClient structured output demo: AI classifies the message and a ticket is saved
    @PostMapping("/tickets")
    public Ticket createTicket(@RequestBody Map<String, String> request) {
        return supportService.createTicket(
                request.getOrDefault("customerName", "Customer"), request.get("message"));
    }

    @GetMapping("/tickets")
    public List<Ticket> getAllTickets() {
        return supportService.getAllTickets();
    }

    @GetMapping("/tickets/priority/{priority}")
    public List<Ticket> getByPriority(@PathVariable String priority) {
        return supportService.getTicketsByPriority(priority);
    }

    @GetMapping("/tickets/{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return supportService.getTicket(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
