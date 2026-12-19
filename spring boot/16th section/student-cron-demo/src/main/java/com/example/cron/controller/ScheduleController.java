package com.example.cron.controller;

import com.example.cron.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // All jobs with their cron expression and next 3 run times
    @GetMapping("/jobs")
    public List<Map<String, Object>> jobs() {
        return scheduleService.listJobs();
    }

    // Try any cron expression before putting it in application.properties
    // Example: /schedule/preview?cron=0 30 8 * * *&count=5&zone=Asia/Kolkata
    @GetMapping("/preview")
    public ResponseEntity<?> preview(@RequestParam String cron,
                                     @RequestParam(defaultValue = "5") int count,
                                     @RequestParam(required = false) String zone) {
        try {
            return ResponseEntity.ok(Map.of("cron", cron, "nextRuns", scheduleService.preview(cron, zone, count)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
