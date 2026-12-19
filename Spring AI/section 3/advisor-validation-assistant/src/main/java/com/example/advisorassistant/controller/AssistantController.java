package com.example.advisorassistant.controller;

import com.example.advisorassistant.entity.AdvisorLog;
import com.example.advisorassistant.entity.ValidationRule;
import com.example.advisorassistant.service.AssistantService;
import com.example.advisorassistant.service.RuleService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AssistantController {

    public record AskRequest(String message) {
    }

    public record RuleRequest(String keyword) {
    }

    private final AssistantService assistantService;
    private final RuleService ruleService;

    public AssistantController(AssistantService assistantService, RuleService ruleService) {
        this.assistantService = assistantService;
        this.ruleService = ruleService;
    }

    @PostMapping("/assistant/ask")
    public Map<String, Object> ask(@RequestBody AskRequest request) {
        AdvisorLog log = assistantService.ask(request.message());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("requestId", log.getRequestId());
        body.put("answer", log.getFinalResponse());
        body.put("validationStatus", log.getValidationStatus());
        body.put("validationReason", log.getValidationReason());
        return body;
    }

    @PostMapping("/rules")
    public ValidationRule addRule(@RequestBody RuleRequest request) {
        return ruleService.create(request.keyword());
    }

    @GetMapping("/rules")
    public List<ValidationRule> listRules() {
        return ruleService.list();
    }

    @DeleteMapping("/rules/{id}")
    public Map<String, String> deleteRule(@PathVariable Long id) {
        ruleService.delete(id);
        return Map.of("message", "Rule deleted");
    }

    @GetMapping("/logs")
    public List<AdvisorLog> logs() {
        return assistantService.logs();
    }

    @GetMapping("/logs/{requestId}")
    public AdvisorLog log(@PathVariable String requestId) {
        return assistantService.log(requestId);
    }
}
