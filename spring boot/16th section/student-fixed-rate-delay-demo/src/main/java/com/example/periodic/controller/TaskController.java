package com.example.periodic.controller;

import com.example.periodic.entity.ReportLog;
import com.example.periodic.entity.StatusLog;
import com.example.periodic.service.TaskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Number of runs and the gap between the last two starts of each task
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return taskService.stats();
    }

    // Last 10 application-status checks (saved by the FIXED RATE task)
    @GetMapping("/status-logs")
    public List<StatusLog> statusLogs() {
        return taskService.latestStatusLogs();
    }

    // Last 10 Student reports (saved by the FIXED DELAY task)
    @GetMapping("/report-logs")
    public List<ReportLog> reportLogs() {
        return taskService.latestReportLogs();
    }

    @PostMapping("/pause")
    public Map<String, Object> pause() {
        taskService.pause();
        return Map.of("paused", taskService.isPaused());
    }

    @PostMapping("/resume")
    public Map<String, Object> resume() {
        taskService.resume();
        return Map.of("paused", taskService.isPaused());
    }
}
