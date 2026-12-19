package com.example.hitl.service;

import com.example.hitl.entity.ApprovalRequest;
import com.example.hitl.repository.ApprovalRequestRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FinanceAgentService {

    private static final Logger log = LoggerFactory.getLogger(FinanceAgentService.class);

    private static final String SYSTEM_PROMPT =
            "You are a finance operations assistant. Use the tools to look up balances and invoices, "
                    + "and to pay invoices or transfer funds. Call only one tool at a time. "
                    + "When a payment or transfer is needed, call the tool directly. The system will ask a "
                    + "human to approve it, so do not ask the user for confirmation yourself. "
                    + "Never say that money has been moved. Say that the action was sent for approval.";

    private final ChatModel chatModel;
    private final ToolCallingManager toolCallingManager;
    private final FinanceTools financeTools;
    private final FinanceService financeService;
    private final ApprovalRequestRepository approvalRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Value("${app.approval.director-threshold:100000}")
    private BigDecimal directorThreshold;

    public FinanceAgentService(ChatModel chatModel,
                               ToolCallingManager toolCallingManager,
                               FinanceTools financeTools,
                               FinanceService financeService,
                               ApprovalRequestRepository approvalRepository,
                               AuditService auditService,
                               ObjectMapper objectMapper) {
        this.chatModel = chatModel;
        this.toolCallingManager = toolCallingManager;
        this.financeTools = financeTools;
        this.financeService = financeService;
        this.approvalRepository = approvalRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    // ------------------------------------------------------------------
    // The human-in-the-loop agent loop
    // ------------------------------------------------------------------
    public Map<String, Object> submit(String userRequest, String requestedBy) {
        if (userRequest == null || userRequest.isBlank() || requestedBy == null || requestedBy.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request and requestedBy are required");
        }
        auditService.record("REQUEST_RECEIVED", requestedBy, userRequest, null);

        // internalToolExecutionEnabled(false): Spring AI will NOT run tools by itself.
        // The model only proposes tool calls and our code decides what happens next.
        ToolCallingChatOptions options = ToolCallingChatOptions.builder()
                .toolCallbacks(financeTools.callbacks())
                .internalToolExecutionEnabled(false)
                .build();

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));
        messages.add(new UserMessage(userRequest));
        Prompt prompt = new Prompt(messages, options);

        Map<String, Object> result = new LinkedHashMap<>();
        List<ApprovalRequest> pending = new ArrayList<>();
        String message = "The assistant stopped after too many steps.";

        try {
            for (int step = 0; step < 5; step++) {
                ChatResponse response = chatModel.call(prompt);

                if (!response.hasToolCalls()) {
                    message = response.getResult().getOutput().getText();
                    break;
                }

                List<AssistantMessage.ToolCall> calls = response.getResult().getOutput().getToolCalls();

                boolean needsApproval = false;
                for (AssistantMessage.ToolCall call : calls) {
                    if (FinanceTools.isSensitive(call.name())) {
                        needsApproval = true;
                        pending.add(createApprovalRequest(userRequest, requestedBy, call));
                    }
                }

                if (needsApproval) {
                    // PAUSE: nothing sensitive was executed. A human must decide.
                    message = "This action moves money, so it was sent for human approval. "
                            + "Approval request id(s): " + ids(pending);
                    break;
                }

                // Only safe tools were requested: let Spring AI run them and continue the conversation
                for (AssistantMessage.ToolCall call : calls) {
                    auditService.record("TOOL_AUTO_EXECUTED", "AI", call.name() + " " + call.arguments(), null);
                }
                ToolExecutionResult executed = toolCallingManager.executeToolCalls(prompt, response);
                prompt = new Prompt(executed.conversationHistory(), options);
            }
        } catch (Exception ex) {
            log.error("Agent run failed: {}", ex.getMessage());
            auditService.record("AGENT_FAILED", "AI", String.valueOf(ex.getMessage()), null);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Agent run failed: " + ex.getMessage());
        }

        result.put("message", message);
        result.put("waitingForApproval", !pending.isEmpty());
        result.put("approvalRequests", pending);
        return result;
    }

    // ------------------------------------------------------------------
    // Save the proposed tool call as a PENDING approval request
    // ------------------------------------------------------------------
    private ApprovalRequest createApprovalRequest(String userRequest, String requestedBy,
                                                  AssistantMessage.ToolCall call) {
        BigDecimal amount = amountOf(call);
        boolean high = amount.compareTo(directorThreshold) >= 0;

        ApprovalRequest request = new ApprovalRequest();
        request.setUserRequest(userRequest);
        request.setRequestedBy(requestedBy);
        request.setToolName(call.name());
        request.setToolArguments(call.arguments());
        request.setAmount(amount);
        request.setRiskLevel(high ? "HIGH" : "MEDIUM");
        request.setRequiredRole(high ? "DIRECTOR" : "MANAGER");
        request.setStatus("PENDING");
        ApprovalRequest saved = approvalRepository.save(request);

        auditService.record("APPROVAL_REQUESTED", "AI",
                call.name() + " " + call.arguments() + " amount=" + amount
                        + " requiredRole=" + saved.getRequiredRole(), saved.getId());
        log.info("Approval request {} created for tool {} (needs {})",
                saved.getId(), call.name(), saved.getRequiredRole());
        return saved;
    }

    private BigDecimal amountOf(AssistantMessage.ToolCall call) {
        try {
            JsonNode arguments = objectMapper.readTree(call.arguments());
            if ("transferFunds".equals(call.name())) {
                return arguments.path("amount").decimalValue();
            }
            if ("payVendorInvoice".equals(call.name())) {
                return financeService.invoiceAmount(arguments.path("invoiceNumber").asText());
            }
        } catch (Exception ex) {
            log.warn("Could not read the amount from {}", call.arguments());
        }
        return BigDecimal.ZERO;
    }

    private String ids(List<ApprovalRequest> list) {
        StringBuilder text = new StringBuilder();
        for (ApprovalRequest request : list) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(request.getId());
        }
        return text.toString();
    }
}
