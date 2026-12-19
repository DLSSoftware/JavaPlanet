package com.example.agentic.controller;

import com.example.agentic.entity.AgentRunLog;
import com.example.agentic.service.AgentOrchestratorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentOrchestratorService service;

    public AgentController(AgentOrchestratorService service) {
        this.service = service;
    }

    // The router agent decides which specialist agent handles the request
    @PostMapping("/ask")
    public AgentRunLog ask(@RequestBody Map<String, String> body) {
        return service.ask(requestText(body), null);
    }

    // Talk directly to one agent: knowledge, automation or report
    @PostMapping("/{agent}/ask")
    public AgentRunLog askAgent(@PathVariable String agent, @RequestBody Map<String, String> body) {
        return service.ask(requestText(body), agent);
    }

    @GetMapping("/runs")
    public List<AgentRunLog> runs() {
        return service.recentRuns();
    }

    private String requestText(Map<String, String> body) {
        String request = body.get("request");
        if (request == null || request.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request is required");
        }
        return request;
    }
}
