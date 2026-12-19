package com.example.dashboard.controller;

import com.example.dashboard.entity.MonitoredService;
import com.example.dashboard.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @PostMapping("/services")
    public ResponseEntity<MonitoredService> register(@RequestBody MonitoredService service) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dashboardService.register(service));
    }

    @GetMapping("/services")
    public List<MonitoredService> getAll() {
        return dashboardService.getAll();
    }

    @PostMapping("/check")
    public List<MonitoredService> checkAll() {
        return dashboardService.checkAll();
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/trace-demo/{item}")
    public Map<String, Object> traceDemo(@PathVariable String item) {
        return dashboardService.traceDemo(item);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dashboardService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
