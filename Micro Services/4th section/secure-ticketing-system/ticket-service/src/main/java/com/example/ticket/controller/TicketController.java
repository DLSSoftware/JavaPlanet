package com.example.ticket.controller;

import com.example.ticket.entity.Ticket;
import com.example.ticket.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket,
                                         @RequestHeader("Authorization") String authHeader,
                                         Authentication authentication) {
        Ticket created = ticketService.createTicket(ticket, authentication.getName(), authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','AGENT')")
    public List<Ticket> getTickets(Authentication authentication) {
        return ticketService.getTickets(authentication.getName(), isAgent(authentication));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','AGENT')")
    public Ticket getTicket(@PathVariable Long id, Authentication authentication) {
        return ticketService.getTicket(id, authentication.getName(), isAgent(authentication));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('AGENT')")
    public Ticket updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ticketService.updateStatus(id, body.get("status"));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('AGENT')")
    public Ticket assignToMe(@PathVariable Long id, Authentication authentication) {
        return ticketService.assignToAgent(id, authentication.getName());
    }

    private boolean isAgent(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));
    }
}
