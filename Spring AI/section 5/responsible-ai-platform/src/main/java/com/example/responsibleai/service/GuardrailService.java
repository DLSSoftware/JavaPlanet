package com.example.responsibleai.service;

import com.example.responsibleai.entity.GuardrailRule;
import com.example.responsibleai.repository.GuardrailRuleRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GuardrailService {

    private static final Set<String> CATEGORIES = Set.of("INJECTION", "TOXICITY", "BIAS");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("\\b\\d{10}\\b");

    private final GuardrailRuleRepository ruleRepository;

    public GuardrailService(GuardrailRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    public List<GuardrailRule> findAll() {
        return ruleRepository.findAll();
    }

    public GuardrailRule create(GuardrailRule rule) {
        String category = rule.getCategory() == null ? "" : rule.getCategory().trim().toUpperCase();
        if (!CATEGORIES.contains(category)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "category must be INJECTION, TOXICITY or BIAS");
        }
        if (rule.getKeyword() == null || rule.getKeyword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "keyword is required");
        }
        rule.setId(null);
        rule.setCategory(category);
        rule.setKeyword(rule.getKeyword().trim().toLowerCase());
        return ruleRepository.save(rule);
    }

    public void delete(Long id) {
        if (!ruleRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found: " + id);
        }
        ruleRepository.deleteById(id);
    }

    /** Returns entries such as "TOXICITY:stupid" for every active rule found in the text. */
    public List<String> findViolations(String text) {
        List<String> violations = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return violations;
        }
        String lower = text.toLowerCase();
        for (GuardrailRule rule : ruleRepository.findByActiveTrue()) {
            if (lower.contains(rule.getKeyword())) {
                violations.add(rule.getCategory() + ":" + rule.getKeyword());
            }
        }
        return violations;
    }

    public boolean hasCategory(List<String> violations, String category) {
        return violations.stream().anyMatch(v -> v.startsWith(category + ":"));
    }

    public boolean containsPii(String text) {
        return text != null && (EMAIL.matcher(text).find() || PHONE.matcher(text).find());
    }

    public String maskPii(String text) {
        if (text == null) {
            return null;
        }
        String masked = EMAIL.matcher(text).replaceAll("[EMAIL REMOVED]");
        return PHONE.matcher(masked).replaceAll("[PHONE REMOVED]");
    }
}
