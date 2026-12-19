package com.example.aiobservability.controller;

import com.example.aiobservability.entity.AiCallLog;
import com.example.aiobservability.service.AiMonitoringService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final AiMonitoringService service;

    public DashboardController(AiMonitoringService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.summary();
    }

    @GetMapping("/recent")
    public List<AiCallLog> recent() {
        return service.recentCalls();
    }

    @GetMapping("/slowest")
    public List<AiCallLog> slowest() {
        return service.slowestCalls();
    }

    @GetMapping("/failures")
    public List<AiCallLog> failures() {
        return service.failedCalls();
    }

    @GetMapping("/models")
    public List<Map<String, Object>> models() {
        return service.modelStatistics();
    }

    @GetMapping("/metrics")
    public Map<String, Object> metrics() {
        return service.micrometerMetrics();
    }
}
