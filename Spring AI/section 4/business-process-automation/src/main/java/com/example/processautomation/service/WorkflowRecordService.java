package com.example.processautomation.service;

import com.example.processautomation.entity.WorkflowRun;
import com.example.processautomation.entity.WorkflowStep;
import com.example.processautomation.repository.WorkflowRunRepository;
import com.example.processautomation.repository.WorkflowStepRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Saves and reads workflow runs and their steps
@Service
public class WorkflowRecordService {

    private final WorkflowRunRepository runRepository;
    private final WorkflowStepRepository stepRepository;

    public WorkflowRecordService(WorkflowRunRepository runRepository, WorkflowStepRepository stepRepository) {
        this.runRepository = runRepository;
        this.stepRepository = stepRepository;
    }

    public WorkflowRun startRun(String workflowType, String inputText) {
        if (inputText == null || inputText.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request is required");
        }
        WorkflowRun run = new WorkflowRun();
        run.setWorkflowType(workflowType);
        run.setInputText(inputText);
        run.setStatus("RUNNING");
        run.setCreatedAt(LocalDateTime.now());
        return runRepository.save(run);
    }

    public void addStep(Long runId, int stepNo, String stepName, String output, long durationMs) {
        WorkflowStep step = new WorkflowStep();
        step.setRunId(runId);
        step.setStepNo(stepNo);
        step.setStepName(stepName);
        step.setOutput(output);
        step.setDurationMs(durationMs);
        stepRepository.save(step);
    }

    public void finishRun(WorkflowRun run, String finalOutput, String status, long startMillis) {
        run.setFinalOutput(finalOutput);
        run.setStatus(status);
        run.setDurationMs(System.currentTimeMillis() - startMillis);
        runRepository.save(run);
    }

    public Map<String, Object> details(Long runId) {
        WorkflowRun run = runRepository.findById(runId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workflow run not found: " + runId));
        List<WorkflowStep> steps = stepRepository.findByRunIdOrderByStepNoAsc(runId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("runId", run.getId());
        result.put("workflowType", run.getWorkflowType());
        result.put("status", run.getStatus());
        result.put("durationMs", run.getDurationMs());
        result.put("input", run.getInputText());
        result.put("finalOutput", run.getFinalOutput());
        result.put("steps", steps);
        return result;
    }

    public List<WorkflowRun> listRuns() {
        return runRepository.findAllByOrderByIdDesc();
    }
}
