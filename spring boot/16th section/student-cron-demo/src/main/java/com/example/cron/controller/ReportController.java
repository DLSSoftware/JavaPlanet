package com.example.cron.controller;

import com.example.cron.entity.ReportLog;
import com.example.cron.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Latest 20 reports. Optional filter: ?type=DAILY
    @GetMapping
    public List<ReportLog> getReports(@RequestParam(required = false) String type) {
        return reportService.getReports(type);
    }

    // Runs a report right now (for testing): DAILY, WEEKLY, OFFICE_HOURS or MONTHLY
    @PostMapping("/run/{type}")
    public ResponseEntity<?> runNow(@PathVariable String type) {
        try {
            return ResponseEntity.ok(reportService.runManually(type));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
