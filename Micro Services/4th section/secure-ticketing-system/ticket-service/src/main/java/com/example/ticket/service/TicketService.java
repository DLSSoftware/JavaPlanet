package com.example.ticket.service;

import com.example.ticket.entity.Ticket;
import com.example.ticket.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);
    private static final Set<String> VALID_STATUS = Set.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final Set<String> VALID_PRIORITY = Set.of("LOW", "MEDIUM", "HIGH");

    private final TicketRepository ticketRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${auth.service.url}")
    private String authServiceUrl;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket createTicket(Ticket request, String username, String authHeader) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        String priority = request.getPriority() == null ? "MEDIUM" : request.getPriority().toUpperCase();
        if (!VALID_PRIORITY.contains(priority)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Priority must be LOW, MEDIUM or HIGH");
        }

        // TOKEN RELAY (service to service): the customer's own token is forwarded to the auth service
        Map<?, ?> profile = fetchProfileWithRelayedToken(authHeader);

        Ticket ticket = new Ticket();
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(priority);
        ticket.setStatus("OPEN");
        ticket.setCreatedBy(username);
        ticket.setCustomerName(String.valueOf(profile.get("fullName")));
        ticket.setCustomerEmail(String.valueOf(profile.get("email")));
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket {} created by {}", saved.getId(), username);
        return saved;
    }

    // CUSTOMER sees only own tickets, AGENT sees all
    public List<Ticket> getTickets(String username, boolean isAgent) {
        return isAgent ? ticketRepository.findAll() : ticketRepository.findByCreatedBy(username);
    }

    public Ticket getTicket(Long id, String username, boolean isAgent) {
        Ticket ticket = findTicket(id);
        if (!isAgent && !ticket.getCreatedBy().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can view only your own tickets");
        }
        return ticket;
    }

    public Ticket updateStatus(Long id, String status) {
        if (status == null || !VALID_STATUS.contains(status.toUpperCase())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be OPEN, IN_PROGRESS, RESOLVED or CLOSED");
        }
        Ticket ticket = findTicket(id);
        ticket.setStatus(status.toUpperCase());
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    public Ticket assignToAgent(Long id, String agentUsername) {
        Ticket ticket = findTicket(id);
        ticket.setAssignedTo(agentUsername);
        if ("OPEN".equals(ticket.getStatus())) {
            ticket.setStatus("IN_PROGRESS");
        }
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    private Ticket findTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found: " + id));
    }

    private Map<?, ?> fetchProfileWithRelayedToken(String authHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authHeader);
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    authServiceUrl + "/auth/me", HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            if (response.getBody() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty profile from auth service");
            }
            return response.getBody();
        } catch (RestClientException e) {
            log.error("Auth service call failed: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Auth service is not reachable");
        }
    }
}
