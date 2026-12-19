package com.example.advisorassistant.service;

import com.example.advisorassistant.entity.ValidationRule;
import com.example.advisorassistant.repository.ValidationRuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RuleService {

    private final ValidationRuleRepository ruleRepository;

    public RuleService(ValidationRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    public ValidationRule create(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Keyword must not be empty");
        }
        ValidationRule rule = new ValidationRule();
        rule.setKeyword(keyword.trim());
        rule.setActive(true);
        return ruleRepository.save(rule);
    }

    public List<ValidationRule> list() {
        return ruleRepository.findAll();
    }

    public void delete(Long id) {
        if (!ruleRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found: " + id);
        }
        ruleRepository.deleteById(id);
    }
}
