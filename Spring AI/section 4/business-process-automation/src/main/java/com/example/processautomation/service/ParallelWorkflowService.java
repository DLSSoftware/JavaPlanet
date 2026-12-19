package com.example.processautomation.service;

import com.example.processautomation.entity.WorkflowRun;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.stereotype.Service;

/**
 * Parallel pattern: several specialist agents analyse the same request at the same time,
 * then an aggregator agent combines their results into one report.
 */
@Service
public class ParallelWorkflowService {

    private static final Map<String, String> SPECIALISTS = new LinkedHashMap<>();

    static {
        SPECIALISTS.put("Finance Analysis", """
                You are a finance specialist. Analyse the business request only from a finance view:
                costs, payments, budget impact and financial risk. Keep it to 4 short bullet points.
                """);
        SPECIALISTS.put("Legal and Compliance Analysis", """
                You are a legal and compliance specialist. Analyse the business request only from a legal
                and compliance view: contracts, policies, regulations and obligations.
                Keep it to 4 short bullet points.
                """);
        SPECIALISTS.put("Operations Analysis", """
                You are an operations specialist. Analyse the business request only from an operations view:
                the teams involved, the effort, the timeline and possible delays. Keep it to 4 short bullet points.
                """);
    }

    private static final String AGGREGATOR_PROMPT = """
            You are a senior manager. Combine the specialist analyses into one decision report with these parts:
            Summary, Key Risks, Recommended Decision and Next Steps. Mention which specialist raised each risk.
            """;

    private final AgentService agentService;
    private final WorkflowRecordService recordService;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    public ParallelWorkflowService(AgentService agentService, WorkflowRecordService recordService) {
        this.agentService = agentService;
        this.recordService = recordService;
    }

    public Map<String, Object> run(String request) {
        WorkflowRun run = recordService.startRun("PARALLEL", request);
        long start = System.currentTimeMillis();
        try {
            // 1. start all specialists at the same time
            List<CompletableFuture<StepResult>> futures = new ArrayList<>();
            for (Map.Entry<String, String> specialist : SPECIALISTS.entrySet()) {
                String name = specialist.getKey();
                String prompt = specialist.getValue();
                futures.add(CompletableFuture.supplyAsync(() -> runSpecialist(name, prompt, request), executor));
            }

            // 2. wait for all of them and save their results
            StringBuilder combined = new StringBuilder();
            int stepNo = 1;
            for (CompletableFuture<StepResult> future : futures) {
                StepResult result = future.join();
                recordService.addStep(run.getId(), stepNo, result.name(), result.output(), result.durationMs());
                combined.append(result.name()).append(":\n").append(result.output()).append("\n\n");
                stepNo++;
            }

            // 3. combine the results into one report
            long stepStart = System.currentTimeMillis();
            String report = agentService.ask(AGGREGATOR_PROMPT,
                    "ORIGINAL REQUEST:\n" + request + "\n\nSPECIALIST ANALYSES:\n" + combined);
            recordService.addStep(run.getId(), stepNo, "Aggregate Final Report", report,
                    System.currentTimeMillis() - stepStart);

            recordService.finishRun(run, report, "COMPLETED", start);
        } catch (Exception e) {
            recordService.finishRun(run, "Workflow failed: " + e.getMessage(), "FAILED", start);
        }
        return recordService.details(run.getId());
    }

    private StepResult runSpecialist(String name, String prompt, String request) {
        long stepStart = System.currentTimeMillis();
        String output = agentService.ask(prompt, request);
        return new StepResult(name, output, System.currentTimeMillis() - stepStart);
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }

    private record StepResult(String name, String output, long durationMs) {
    }
}
