package com.example.processautomation.service;

import com.example.processautomation.entity.WorkflowRun;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Sequential pattern (prompt chaining): the output of one step becomes the input of the next.
 * Business request -> extract details -> assess priority and risk -> draft action plan and reply.
 */
@Service
public class SequentialWorkflowService {

    private static final String EXTRACT_PROMPT = """
            You are a business process analyst. Read the incoming business request and extract the key details
            as a short bullet list: who is asking, the topic, amounts, dates, and the main thing they want.
            Do not add information that is not in the request.
            """;

    private static final String ASSESS_PROMPT = """
            You are a risk and priority assessor. From the extracted request details, assign a priority
            (HIGH, MEDIUM or LOW) and a business risk level (HIGH, MEDIUM or LOW).
            Give one short reason for each.
            """;

    private static final String ACTION_PROMPT = """
            You are a business operations manager. Using the original request, the extracted details and the
            assessment, write: 1) a numbered action plan with the responsible team for each action,
            and 2) a short, polite reply to the person who sent the request.
            """;

    private final AgentService agentService;
    private final WorkflowRecordService recordService;

    public SequentialWorkflowService(AgentService agentService, WorkflowRecordService recordService) {
        this.agentService = agentService;
        this.recordService = recordService;
    }

    public Map<String, Object> run(String request) {
        WorkflowRun run = recordService.startRun("SEQUENTIAL", request);
        long start = System.currentTimeMillis();
        try {
            long stepStart = System.currentTimeMillis();
            String details = agentService.ask(EXTRACT_PROMPT, request);
            recordService.addStep(run.getId(), 1, "Extract Details", details, System.currentTimeMillis() - stepStart);

            stepStart = System.currentTimeMillis();
            String assessment = agentService.ask(ASSESS_PROMPT, details);
            recordService.addStep(run.getId(), 2, "Assess Priority and Risk", assessment, System.currentTimeMillis() - stepStart);

            stepStart = System.currentTimeMillis();
            String actionInput = "ORIGINAL REQUEST:\n" + request
                    + "\n\nEXTRACTED DETAILS:\n" + details
                    + "\n\nASSESSMENT:\n" + assessment;
            String plan = agentService.ask(ACTION_PROMPT, actionInput);
            recordService.addStep(run.getId(), 3, "Draft Action Plan and Reply", plan, System.currentTimeMillis() - stepStart);

            recordService.finishRun(run, plan, "COMPLETED", start);
        } catch (Exception e) {
            recordService.finishRun(run, "Workflow failed: " + e.getMessage(), "FAILED", start);
        }
        return recordService.details(run.getId());
    }
}
