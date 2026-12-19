package com.example.aisummary.controller;

import com.example.aisummary.entity.SummaryRecord;
import com.example.aisummary.service.SummaryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final SummaryService service;

    public SummaryController(SummaryService service) {
        this.service = service;
    }

    @PostMapping
    public SummaryRecord summarize(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "text is required");
        }
        return service.summarize(text);
    }

    @GetMapping("/history")
    public List<SummaryRecord> history() {
        return service.history();
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return service.info();
    }
}
