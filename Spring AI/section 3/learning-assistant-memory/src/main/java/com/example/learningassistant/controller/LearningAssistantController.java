package com.example.learningassistant.controller;

import com.example.learningassistant.entity.ChatHistory;
import com.example.learningassistant.entity.Learner;
import com.example.learningassistant.entity.LearningSession;
import com.example.learningassistant.service.LearnerService;
import com.example.learningassistant.service.LearningAssistantService;
import com.example.learningassistant.service.LearningSessionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LearningAssistantController {

    public record LearnerRequest(String name, String level, String goal, String preferredStyle) {
    }

    public record SessionRequest(Long learnerId, String title) {
    }

    public record ChatRequest(String message) {
    }

    private final LearnerService learnerService;
    private final LearningSessionService sessionService;
    private final LearningAssistantService assistantService;

    public LearningAssistantController(LearnerService learnerService,
                                       LearningSessionService sessionService,
                                       LearningAssistantService assistantService) {
        this.learnerService = learnerService;
        this.sessionService = sessionService;
        this.assistantService = assistantService;
    }

    @PostMapping("/learners")
    public Learner createLearner(@RequestBody LearnerRequest request) {
        Learner learner = new Learner();
        learner.setName(request.name());
        learner.setLevel(request.level());
        learner.setGoal(request.goal());
        learner.setPreferredStyle(request.preferredStyle());
        return learnerService.create(learner);
    }

    @PostMapping("/sessions")
    public LearningSession startSession(@RequestBody SessionRequest request) {
        return sessionService.start(request.learnerId(), request.title());
    }

    @GetMapping("/learners/{learnerId}/sessions")
    public List<LearningSession> listSessions(@PathVariable Long learnerId) {
        return sessionService.listForLearner(learnerId);
    }

    @PostMapping("/sessions/{sessionId}/chat")
    public Map<String, String> chat(@PathVariable String sessionId, @RequestBody ChatRequest request) {
        String answer = assistantService.chat(sessionId, request.message());
        return Map.of("sessionId", sessionId, "question", request.message(), "answer", answer);
    }

    @GetMapping("/sessions/{sessionId}/history")
    public List<ChatHistory> history(@PathVariable String sessionId) {
        return sessionService.history(sessionId);
    }

    @PutMapping("/sessions/{sessionId}/close")
    public LearningSession close(@PathVariable String sessionId) {
        return sessionService.close(sessionId);
    }

    @DeleteMapping("/sessions/{sessionId}/memory")
    public Map<String, String> clearMemory(@PathVariable String sessionId) {
        sessionService.clearMemory(sessionId);
        return Map.of("sessionId", sessionId, "message", "Conversation memory cleared");
    }
}
