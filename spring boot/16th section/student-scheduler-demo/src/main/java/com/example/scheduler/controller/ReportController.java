package com.example.scheduler.controller;

import com.example.scheduler.entity.DailyReport;
import com.example.scheduler.service.ReportService;
import org.springframework.http.HttpStatus;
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

    // All reports saved by the scheduled job (newest first)
    @GetMapping
    public List<DailyReport> getAll() {
        return reportService.getAllReports();
    }

    @GetMapping("/latest")
    public ResponseEntity<?> latest() {
        return reportService.getLatestReport()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No report generated yet - wait for the scheduler or call POST /reports/run")));
    }

    // Runs the same logic as the scheduled job right now (for testing)
    @PostMapping("/run")
    public DailyReport runNow() {
        return reportService.generateDailyReport("MANUAL");
    }
}
