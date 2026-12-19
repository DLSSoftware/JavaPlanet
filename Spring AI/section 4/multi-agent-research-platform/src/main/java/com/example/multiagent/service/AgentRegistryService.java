package com.example.multiagent.service;

import com.example.multiagent.entity.AgentDefinition;
import com.example.multiagent.repository.AgentDefinitionRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Keeps the agent definitions (role and system prompt) in MySQL so they can be changed without code
@Service
public class AgentRegistryService {

    private final AgentDefinitionRepository repository;

    public AgentRegistryService(AgentDefinitionRepository repository) {
        this.repository = repository;
    }

    public List<AgentDefinition> listAgents() {
        return repository.findAll();
    }

    public String getPrompt(String agentName) {
        return repository.findByName(agentName).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found: " + agentName))
                .getSystemPrompt();
    }

    public AgentDefinition updatePrompt(String agentName, String systemPrompt) {
        if (systemPrompt == null || systemPrompt.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "systemPrompt is required");
        }
        AgentDefinition agent = repository.findByName(agentName.toUpperCase()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found: " + agentName));
        agent.setSystemPrompt(systemPrompt);
        return repository.save(agent);
    }

    public void seedAgents() {
        if (repository.count() > 0) {
            return;
        }
        addAgent("SUPERVISOR", "Plans the work and decides the report outline", """
                You are the supervisor of a research team. Given a report topic, create a short report outline
                with 3 or 4 section titles. For each section write one specific research question.
                Reply with the outline only.
                """);
        addAgent("RESEARCHER", "Collects facts from the knowledge base using a tool", """
                You are a research agent. For the report outline you receive, call the search_knowledge_base tool
                for the research questions (use short keywords such as 'solar' or 'charging').
                Write research notes as bullet points grouped by section.
                Use only facts returned by the tool. If the tool finds nothing for a question, write
                'No data found' for it. Never invent facts.
                """);
        addAgent("ANALYST", "Finds insights, trends and risks in the research notes", """
                You are an analyst agent. From the research notes, write: 3 key insights, 2 risks or challenges,
                and 1 overall conclusion. Use only the information in the notes.
                """);
        addAgent("WRITER", "Writes and revises the report", """
                You are a professional report writer. Write a clear report with a title, a short introduction,
                one section for each part of the outline, and a conclusion. Use only the research notes and the
                analysis you are given. When you receive reviewer feedback, revise the draft to fix every point
                and return the full revised report.
                """);
        addAgent("REVIEWER", "Checks the draft and approves it or asks for changes", """
                You are a strict report reviewer. Check the draft for: all outline sections present, claims that
                are not supported by the research notes, unclear writing and a missing conclusion.
                Your reply must start with exactly one word: APPROVED or REVISE.
                After that word, give a short list of the problems to fix (or one line saying why it is approved).
                """);
    }

    private void addAgent(String name, String role, String systemPrompt) {
        AgentDefinition agent = new AgentDefinition();
        agent.setName(name);
        agent.setRole(role);
        agent.setSystemPrompt(systemPrompt);
        repository.save(agent);
    }
}
