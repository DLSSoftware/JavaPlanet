package com.example.multiagent.service;

import com.example.multiagent.entity.AgentMessage;
import com.example.multiagent.entity.ResearchJob;
import com.example.multiagent.repository.AgentMessageRepository;
import com.example.multiagent.repository.ResearchJobRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * The orchestrator coordinates the team:
 * SUPERVISOR (outline) -> RESEARCHER (facts, uses a tool) -> ANALYST (insights)
 * -> WRITER (draft) -> REVIEWER (approve or revise) -> back to WRITER until approved.
 * The output of each agent is handed to the next agent as its input.
 */
@Service
public class OrchestratorService {

    private static final int MAX_REVISIONS = 2;

    private final AgentService agentService;
    private final ResearchToolService toolService;
    private final ResearchJobRepository jobRepository;
    private final AgentMessageRepository messageRepository;

    public OrchestratorService(AgentService agentService,
                               ResearchToolService toolService,
                               ResearchJobRepository jobRepository,
                               AgentMessageRepository messageRepository) {
        this.agentService = agentService;
        this.toolService = toolService;
        this.jobRepository = jobRepository;
        this.messageRepository = messageRepository;
    }

    public Map<String, Object> generateReport(String topic) {
        if (topic == null || topic.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "topic is required");
        }
        ResearchJob job = new ResearchJob();
        job.setTopic(topic);
        job.setStatus("RUNNING");
        job.setCreatedAt(LocalDateTime.now());
        job = jobRepository.save(job);

        long start = System.currentTimeMillis();
        try {
            // 1. Supervisor plans the outline
            String outline = callAgent(job, "SUPERVISOR", "RESEARCHER", "REPORT TOPIC: " + topic, false);

            // 2. Researcher collects facts using the knowledge base tool
            String notes = callAgent(job, "RESEARCHER", "ANALYST",
                    "REPORT TOPIC: " + topic + "\n\nOUTLINE:\n" + outline, true);

            // 3. Analyst finds insights and risks
            String analysis = callAgent(job, "ANALYST", "WRITER",
                    "REPORT TOPIC: " + topic + "\n\nRESEARCH NOTES:\n" + notes, false);

            // 4. Writer drafts the report
            String context = "REPORT TOPIC: " + topic + "\n\nOUTLINE:\n" + outline
                    + "\n\nRESEARCH NOTES:\n" + notes + "\n\nANALYSIS:\n" + analysis;
            String draft = callAgent(job, "WRITER", "REVIEWER", context, false);

            // 5. Reviewer checks the draft; the writer revises until approved or the limit is reached
            String review = callAgent(job, "REVIEWER", "SUPERVISOR",
                    "RESEARCH NOTES:\n" + notes + "\n\nDRAFT:\n" + draft, false);
            int round = 0;
            while (!isApproved(review) && round < MAX_REVISIONS) {
                round++;
                draft = callAgent(job, "WRITER", "REVIEWER",
                        context + "\n\nCURRENT DRAFT:\n" + draft + "\n\nREVIEWER FEEDBACK:\n" + review, false);
                review = callAgent(job, "REVIEWER", "SUPERVISOR",
                        "RESEARCH NOTES:\n" + notes + "\n\nDRAFT:\n" + draft, false);
            }

            job.setFinalReport(draft);
            job.setRevisionRounds(round);
            job.setApprovedByReviewer(isApproved(review));
            job.setStatus("COMPLETED");
        } catch (Exception e) {
            job.setFinalReport("The team failed: " + e.getMessage());
            job.setStatus("FAILED");
        }
        job.setDurationMs(System.currentTimeMillis() - start);
        job = jobRepository.save(job);

        return details(job.getId());
    }

    public Map<String, Object> details(Long jobId) {
        ResearchJob job = jobRepository.findById(jobId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report job not found: " + jobId));
        List<AgentMessage> messages = messageRepository.findByJobIdOrderBySequenceNoAsc(jobId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jobId", job.getId());
        result.put("topic", job.getTopic());
        result.put("status", job.getStatus());
        result.put("approvedByReviewer", job.isApprovedByReviewer());
        result.put("revisionRounds", job.getRevisionRounds());
        result.put("durationMs", job.getDurationMs());
        result.put("finalReport", job.getFinalReport());
        result.put("agentMessages", messages);
        return result;
    }

    public List<ResearchJob> listJobs() {
        return jobRepository.findAllByOrderByIdDesc();
    }

    private String callAgent(ResearchJob job, String agentName, String sentTo, String input, boolean useTools) {
        long start = System.currentTimeMillis();
        String output = useTools
                ? agentService.askWithTools(agentName, input, toolService)
                : agentService.ask(agentName, input);

        AgentMessage message = new AgentMessage();
        message.setJobId(job.getId());
        message.setSequenceNo(messageRepository.countByJobId(job.getId()) + 1);
        message.setAgentName(agentName);
        message.setSentTo(sentTo);
        message.setInputText(input);
        message.setOutputText(output);
        message.setDurationMs(System.currentTimeMillis() - start);
        messageRepository.save(message);
        return output;
    }

    private boolean isApproved(String review) {
        return review != null && review.trim().toUpperCase().startsWith("APPROVED");
    }
}
