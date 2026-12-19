package com.example.processautomation.service;

import com.example.processautomation.entity.WorkflowRun;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Routing pattern: a router agent classifies the request, then the request is handled
 * by the specialist agent for that category.
 */
@Service
public class RoutingWorkflowService {

    private static final String ROUTER_PROMPT = """
            You are a request router. Classify the business request into exactly one category:
            BILLING, TECHNICAL, HR or SALES.
            Reply with only the category word in capital letters and nothing else.
            """;

    private static final String GENERAL_PROMPT = """
            You are a general business assistant. Answer the request politely and clearly,
            and say which team should follow up.
            """;

    private static final Map<String, String> HANDLERS = new LinkedHashMap<>();

    static {
        HANDLERS.put("BILLING", """
                You are a billing specialist. Handle the request about invoices, payments, refunds or charges.
                Explain the steps to resolve it and write a short reply to the customer.
                """);
        HANDLERS.put("TECHNICAL", """
                You are a technical support specialist. Handle the request about a product or system problem.
                Give troubleshooting steps in order and write a short reply to the customer.
                """);
        HANDLERS.put("HR", """
                You are an HR specialist. Handle the request about leave, payroll, hiring or workplace policy.
                Explain the relevant process and write a short reply to the employee.
                """);
        HANDLERS.put("SALES", """
                You are a sales specialist. Handle the request about pricing, plans, demos or purchases.
                Suggest the best next step and write a short reply to the customer.
                """);
    }

    private final AgentService agentService;
    private final WorkflowRecordService recordService;

    public RoutingWorkflowService(AgentService agentService, WorkflowRecordService recordService) {
        this.agentService = agentService;
        this.recordService = recordService;
    }

    public Map<String, Object> run(String request) {
        WorkflowRun run = recordService.startRun("ROUTING", request);
        long start = System.currentTimeMillis();
        try {
            // 1. the router decides the category
            long stepStart = System.currentTimeMillis();
            String answer = agentService.ask(ROUTER_PROMPT, request);
            String category = answer == null ? "" : answer.trim().toUpperCase();
            if (!HANDLERS.containsKey(category)) {
                category = "GENERAL";
            }
            recordService.addStep(run.getId(), 1, "Route Request", category, System.currentTimeMillis() - stepStart);

            // 2. the specialist for that category handles it
            stepStart = System.currentTimeMillis();
            String handlerPrompt = HANDLERS.getOrDefault(category, GENERAL_PROMPT);
            String result = agentService.ask(handlerPrompt, request);
            recordService.addStep(run.getId(), 2, category + " Handler", result, System.currentTimeMillis() - stepStart);

            recordService.finishRun(run, result, "COMPLETED", start);
        } catch (Exception e) {
            recordService.finishRun(run, "Workflow failed: " + e.getMessage(), "FAILED", start);
        }
        return recordService.details(run.getId());
    }
}
