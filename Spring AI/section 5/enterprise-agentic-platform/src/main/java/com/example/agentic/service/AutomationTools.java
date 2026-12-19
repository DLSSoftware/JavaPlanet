package com.example.agentic.service;

import com.example.agentic.entity.Ticket;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Tools used by the Automation Agent (can change data)
@Component
public class AutomationTools {

    private final TicketService ticketService;
    private final ToolUsageTracker tracker;

    public AutomationTools(TicketService ticketService, ToolUsageTracker tracker) {
        this.ticketService = ticketService;
        this.tracker = tracker;
    }

    @Tool(description = "Create a new support ticket and return its ticket id.")
    public String createTicket(
            @ToolParam(description = "short ticket title") String title,
            @ToolParam(description = "detailed description of the problem or request") String description,
            @ToolParam(description = "department such as IT, HR or Finance") String department) {
        tracker.add("createTicket");
        try {
            Ticket ticket = ticketService.create(title, description, department);
            return "Ticket created with id " + ticket.getId() + " and status " + ticket.getStatus();
        } catch (Exception ex) {
            return "Could not create ticket: " + ex.getMessage();
        }
    }

    @Tool(description = "Change the status of an existing ticket. "
            + "Allowed statuses are OPEN, IN_PROGRESS, RESOLVED and CLOSED.")
    public String updateTicketStatus(
            @ToolParam(description = "ticket id number") Long ticketId,
            @ToolParam(description = "new status") String status) {
        tracker.add("updateTicketStatus");
        try {
            Ticket ticket = ticketService.updateStatus(ticketId, status);
            return "Ticket " + ticket.getId() + " is now " + ticket.getStatus();
        } catch (Exception ex) {
            return "Could not update ticket: " + ex.getMessage();
        }
    }

    @Tool(description = "List all tickets that are currently OPEN.")
    public String listOpenTickets() {
        tracker.add("listOpenTickets");
        List<Ticket> tickets = ticketService.list("OPEN");
        if (tickets.isEmpty()) {
            return "There are no open tickets.";
        }
        StringBuilder text = new StringBuilder();
        for (Ticket ticket : tickets) {
            text.append("Ticket ").append(ticket.getId())
                    .append(" | ").append(ticket.getTitle())
                    .append(" | ").append(ticket.getDepartment())
                    .append(" | ").append(ticket.getStatus())
                    .append("\n");
        }
        return text.toString();
    }
}
