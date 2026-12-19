package com.example.agentic.service;

import com.example.agentic.entity.Ticket;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

// Tools used by the Reporting Agent (read only)
@Component
public class ReportTools {

    private final TicketService ticketService;
    private final ToolUsageTracker tracker;

    public ReportTools(TicketService ticketService, ToolUsageTracker tracker) {
        this.ticketService = ticketService;
        this.tracker = tracker;
    }

    @Tool(description = "Get the number of tickets in each status: OPEN, IN_PROGRESS, RESOLVED, CLOSED.")
    public String getTicketStatistics() {
        tracker.add("getTicketStatistics");
        return ticketService.statistics().toString();
    }

    @Tool(description = "List the latest tickets of all statuses (maximum 30).")
    public String listAllTickets() {
        tracker.add("listAllTickets");
        List<Ticket> tickets = ticketService.list(null);
        if (tickets.isEmpty()) {
            return "There are no tickets.";
        }
        StringBuilder text = new StringBuilder();
        int count = 0;
        for (Ticket ticket : tickets) {
            if (count++ == 30) {
                break;
            }
            text.append("Ticket ").append(ticket.getId())
                    .append(" | ").append(ticket.getTitle())
                    .append(" | ").append(ticket.getDepartment())
                    .append(" | ").append(ticket.getStatus())
                    .append("\n");
        }
        return text.toString();
    }
}
