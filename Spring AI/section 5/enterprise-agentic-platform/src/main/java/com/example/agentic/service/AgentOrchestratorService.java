package com.example.agentic.service;

import com.example.agentic.entity.AgentRunLog;
import com.example.agentic.repository.AgentRunLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AgentOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(AgentOrchestratorService.class);

    private static final String ROUTER_PROMPT =
            "You are the router of an enterprise assistant. Read the user's request and choose one agent. "
                    + "KNOWLEDGE: questions about company policies, guides and how-to information. "
                    + "AUTOMATION: requests to create a ticket, change a ticket status or list open tickets. "
                    + "REPORT: requests for ticket statistics, summaries or management reports. "
                    + "Reply with exactly one word: KNOWLEDGE, AUTOMATION or REPORT.";

    private static final String KNOWLEDGE_PROMPT =
            "You are the Knowledge Agent of a company. Always use the searchKnowledgeBase tool first. "
                    + "Answer only from the tool result. If nothing is found, say the information is not "
                    + "available in the knowledge base. Keep the answer short and mention the article title.";

    private static final String AUTOMATION_PROMPT =
            "You are the Automation Agent of a company. Use your tools to create tickets, update ticket "
                    + "status and list open tickets. Never invent ticket ids. After the action, confirm "
                    + "clearly what was done, including the ticket id.";

    private static final String REPORT_PROMPT =
            "You are the Reporting Agent of a company. Use your tools to read ticket data and write a short "
                    + "management report with the numbers. Do not change any data.";

    private final ChatClient chatClient;
    private final AgentRunLogRepository runRepository;
    private final KnowledgeTools knowledgeTools;
    private final AutomationTools automationTools;
    private final ReportTools reportTools;
    private final ToolUsageTracker tracker;

    public AgentOrchestratorService(ChatClient.Builder builder,
                                    AgentRunLogRepository runRepository,
                                    KnowledgeTools knowledgeTools,
                                    AutomationTools automationTools,
                                    ReportTools reportTools,
                                    ToolUsageTracker tracker) {
        this.chatClient = builder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
        this.runRepository = runRepository;
        this.knowledgeTools = knowledgeTools;
        this.automationTools = automationTools;
        this.reportTools = reportTools;
        this.tracker = tracker;
    }

    // forcedAgent = null means "let the router agent decide"
    public AgentRunLog ask(String request, String forcedAgent) {
        String chosen = forcedAgent == null ? null : normalize(forcedAgent);

        AgentRunLog entry = new AgentRunLog();
        entry.setUserRequest(request);
        tracker.reset();
        long start = System.nanoTime();

        try {
            String agent = chosen != null ? chosen : route(request);
            entry.setAgentName(agent);

            String answer = runAgent(agent, request);

            entry.setResponse(answer);
            entry.setStatus("SUCCESS");
            entry.setToolsUsed(tracker.summary());
            entry.setLatencyMs((System.nanoTime() - start) / 1_000_000);
            log.info("Agent run SUCCESS agent={} tools={} latencyMs={}",
                    agent, entry.getToolsUsed(), entry.getLatencyMs());
            return runRepository.save(entry);

        } catch (Exception ex) {
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            if (message.length() > 900) {
                message = message.substring(0, 900);
            }
            entry.setStatus("FAILED");
            entry.setErrorMessage(message);
            entry.setToolsUsed(tracker.summary());
            entry.setLatencyMs((System.nanoTime() - start) / 1_000_000);
            runRepository.save(entry);

            log.error("Agent run FAILED reason={}", message);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Agent run failed: " + message);
        } finally {
            tracker.clear();
        }
    }

    public List<AgentRunLog> recentRuns() {
        return runRepository.findTop20ByOrderByCreatedAtDesc();
    }

    // Router agent: one short model call that picks the specialist agent
    private String route(String request) {
        String label = chatClient.prompt().system(ROUTER_PROMPT).user(request).call().content();
        String upper = label == null ? "" : label.trim().toUpperCase();
        if (upper.contains("AUTOMATION")) {
            return "AUTOMATION";
        }
        if (upper.contains("REPORT")) {
            return "REPORT";
        }
        return "KNOWLEDGE";
    }

    // Specialist agents: each has its own instructions and its own tools
    private String runAgent(String agent, String request) {
        switch (agent) {
            case "AUTOMATION":
                return chatClient.prompt().system(AUTOMATION_PROMPT).user(request)
                        .tools(automationTools).call().content();
            case "REPORT":
                return chatClient.prompt().system(REPORT_PROMPT).user(request)
                        .tools(reportTools).call().content();
            default:
                return chatClient.prompt().system(KNOWLEDGE_PROMPT).user(request)
                        .tools(knowledgeTools).call().content();
        }
    }

    private String normalize(String agent) {
        String upper = agent.trim().toUpperCase();
        if (upper.equals("KNOWLEDGE") || upper.equals("AUTOMATION") || upper.equals("REPORT")) {
            return upper;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "agent must be knowledge, automation or report");
    }
}
