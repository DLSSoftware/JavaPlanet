package com.example.processautomation.controller;

import com.example.processautomation.entity.WorkflowRun;
import com.example.processautomation.service.ParallelWorkflowService;
import com.example.processautomation.service.RoutingWorkflowService;
import com.example.processautomation.service.SequentialWorkflowService;
import com.example.processautomation.service.WorkflowRecordService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final SequentialWorkflowService sequentialService;
    private final ParallelWorkflowService parallelService;
    private final RoutingWorkflowService routingService;
    private final WorkflowRecordService recordService;

    public WorkflowController(SequentialWorkflowService sequentialService,
                              ParallelWorkflowService parallelService,
                              RoutingWorkflowService routingService,
                              WorkflowRecordService recordService) {
        this.sequentialService = sequentialService;
        this.parallelService = parallelService;
        this.routingService = routingService;
        this.recordService = recordService;
    }

    @PostMapping("/sequential")
    public Map<String, Object> sequential(@RequestBody Map<String, String> body) {
        return sequentialService.run(body.get("request"));
    }

    @PostMapping("/parallel")
    public Map<String, Object> parallel(@RequestBody Map<String, String> body) {
        return parallelService.run(body.get("request"));
    }

    @PostMapping("/routing")
    public Map<String, Object> routing(@RequestBody Map<String, String> body) {
        return routingService.run(body.get("request"));
    }

    @GetMapping("/runs")
    public List<WorkflowRun> runs() {
        return recordService.listRuns();
    }

    @GetMapping("/runs/{runId}")
    public Map<String, Object> runDetails(@PathVariable Long runId) {
        return recordService.details(runId);
    }
}
