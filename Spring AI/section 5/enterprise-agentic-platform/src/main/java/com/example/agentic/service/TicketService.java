package com.example.agentic.service;

import com.example.agentic.entity.Ticket;
import com.example.agentic.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TicketService {

    private static final List<String> STATUSES = List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    public Ticket create(String title, String description, String department) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setDepartment(department == null || department.isBlank() ? "General" : department);
        ticket.setStatus("OPEN");
        return repository.save(ticket);
    }

    public List<Ticket> list(String status) {
        if (status == null || status.isBlank()) {
            return repository.findAllByOrderByCreatedAtDesc();
        }
        return repository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase());
    }

    public Ticket updateStatus(Long id, String status) {
        String newStatus = status == null ? "" : status.trim().toUpperCase();
        if (!STATUSES.contains(newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "status must be one of " + STATUSES);
        }
        Ticket ticket = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket " + id + " not found"));
        ticket.setStatus(newStatus);
        return repository.save(ticket);
    }

    public Map<String, Long> statistics() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (String status : STATUSES) {
            map.put(status, repository.countByStatus(status));
        }
        return map;
    }
}
