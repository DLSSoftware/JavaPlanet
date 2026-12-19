package com.example.aievaluation.controller;

import com.example.aievaluation.entity.EvaluationRun;
import com.example.aievaluation.entity.TestResult;
import com.example.aievaluation.service.EvaluationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/run")
    public EvaluationRun run(@RequestParam(defaultValue = "ALL") String type) {
        return evaluationService.run(type);
    }

    @GetMapping
    public List<EvaluationRun> runs() {
        return evaluationService.runs();
    }

    @GetMapping("/{id}")
    public EvaluationRun run(@PathVariable Long id) {
        return evaluationService.getRun(id);
    }

    @GetMapping("/{id}/results")
    public List<TestResult> results(@PathVariable Long id) {
        return evaluationService.results(id);
    }

    @GetMapping("/{id}/failures")
    public List<TestResult> failures(@PathVariable Long id) {
        return evaluationService.failures(id);
    }
}
