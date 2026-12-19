package com.example.multiagent.controller;

import com.example.multiagent.entity.AgentDefinition;
import com.example.multiagent.entity.KnowledgeArticle;
import com.example.multiagent.entity.ResearchJob;
import com.example.multiagent.service.AgentRegistryService;
import com.example.multiagent.service.OrchestratorService;
import com.example.multiagent.service.ResearchToolService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform")
public class PlatformController {

    private final OrchestratorService orchestratorService;
    private final AgentRegistryService registryService;
    private final ResearchToolService toolService;

    public PlatformController(OrchestratorService orchestratorService,
                              AgentRegistryService registryService,
                              ResearchToolService toolService) {
        this.orchestratorService = orchestratorService;
        this.registryService = registryService;
        this.toolService = toolService;
    }

    @PostMapping("/reports")
    public Map<String, Object> generateReport(@RequestBody Map<String, String> body) {
        return orchestratorService.generateReport(body.get("topic"));
    }

    @GetMapping("/reports")
    public List<ResearchJob> reports() {
        return orchestratorService.listJobs();
    }

    @GetMapping("/reports/{jobId}")
    public Map<String, Object> reportDetails(@PathVariable Long jobId) {
        return orchestratorService.details(jobId);
    }

    @GetMapping("/agents")
    public List<AgentDefinition> agents() {
        return registryService.listAgents();
    }

    @PutMapping("/agents/{agentName}")
    public AgentDefinition updateAgent(@PathVariable String agentName, @RequestBody Map<String, String> body) {
        return registryService.updatePrompt(agentName, body.get("systemPrompt"));
    }

    @GetMapping("/knowledge")
    public List<KnowledgeArticle> knowledge() {
        return toolService.listArticles();
    }

    @PostMapping("/knowledge")
    public ResponseEntity<KnowledgeArticle> addKnowledge(@RequestBody KnowledgeArticle article) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toolService.addArticle(article));
    }
}
