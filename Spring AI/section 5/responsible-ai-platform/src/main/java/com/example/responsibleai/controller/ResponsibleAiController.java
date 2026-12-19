package com.example.responsibleai.controller;

import com.example.responsibleai.entity.ValidationReport;
import com.example.responsibleai.service.ResponsibleAiService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class ResponsibleAiController {

    private final ResponsibleAiService responsibleAiService;

    public ResponsibleAiController(ResponsibleAiService responsibleAiService) {
        this.responsibleAiService = responsibleAiService;
    }

    @PostMapping("/ask")
    public ValidationReport ask(@RequestBody Map<String, String> body) {
        return responsibleAiService.ask(body.get("question"));
    }

    @PostMapping("/validate")
    public Map<String, Object> validate(@RequestBody Map<String, String> body) {
        return responsibleAiService.validateText(body.get("text"));
    }

    @GetMapping("/reports")
    public List<ValidationReport> reports() {
        return responsibleAiService.reports();
    }

    @GetMapping("/reports/{id}")
    public ValidationReport report(@PathVariable Long id) {
        return responsibleAiService.report(id);
    }

    @GetMapping("/reports/stats")
    public Map<String, Long> stats() {
        return responsibleAiService.stats();
    }
}
