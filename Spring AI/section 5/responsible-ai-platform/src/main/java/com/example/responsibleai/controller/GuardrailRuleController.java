package com.example.responsibleai.controller;

import com.example.responsibleai.entity.GuardrailRule;
import com.example.responsibleai.service.GuardrailService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rules")
public class GuardrailRuleController {

    private final GuardrailService guardrailService;

    public GuardrailRuleController(GuardrailService guardrailService) {
        this.guardrailService = guardrailService;
    }

    @GetMapping
    public List<GuardrailRule> list() {
        return guardrailService.findAll();
    }

    @PostMapping
    public ResponseEntity<GuardrailRule> create(@RequestBody GuardrailRule rule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guardrailService.create(rule));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        guardrailService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
