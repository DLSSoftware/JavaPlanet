package com.example.aievaluation.service;

import com.example.aievaluation.entity.TestCase;
import com.example.aievaluation.repository.TestCaseRepository;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TestCaseService {

    private static final Set<String> TYPES = Set.of("LLM", "RAG", "AGENT");

    private final TestCaseRepository testCaseRepository;

    public TestCaseService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    public List<TestCase> findAll() {
        return testCaseRepository.findAll();
    }

    public TestCase create(TestCase testCase) {
        String type = testCase.getType() == null ? "" : testCase.getType().trim().toUpperCase();
        if (!TYPES.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type must be LLM, RAG or AGENT");
        }
        if (isBlank(testCase.getName()) || isBlank(testCase.getQuestion()) || isBlank(testCase.getExpectedAnswer())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, question and expectedAnswer are required");
        }
        testCase.setId(null);
        testCase.setType(type);
        return testCaseRepository.save(testCase);
    }

    public void delete(Long id) {
        if (!testCaseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test case not found: " + id);
        }
        testCaseRepository.deleteById(id);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
