package com.example.learningassistant.service;

import com.example.learningassistant.entity.ChatHistory;
import com.example.learningassistant.entity.LearningSession;
import com.example.learningassistant.repository.ChatHistoryRepository;
import com.example.learningassistant.repository.LearningSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LearningSessionService {

    private final LearningSessionRepository sessionRepository;
    private final ChatHistoryRepository chatHistoryRepository;
    private final LearnerService learnerService;
    private final MySqlChatMemory chatMemory;

    public LearningSessionService(LearningSessionRepository sessionRepository,
                                  ChatHistoryRepository chatHistoryRepository,
                                  LearnerService learnerService,
                                  MySqlChatMemory chatMemory) {
        this.sessionRepository = sessionRepository;
        this.chatHistoryRepository = chatHistoryRepository;
        this.learnerService = learnerService;
        this.chatMemory = chatMemory;
    }

    public LearningSession start(Long learnerId, String title) {
        learnerService.get(learnerId); // validates the learner exists
        LearningSession session = new LearningSession();
        session.setId(UUID.randomUUID().toString());
        session.setLearnerId(learnerId);
        session.setTitle(title);
        session.setStatus("ACTIVE");
        session.setCreatedAt(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    public LearningSession get(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found: " + sessionId));
    }

    public List<LearningSession> listForLearner(Long learnerId) {
        return sessionRepository.findByLearnerIdOrderByCreatedAtDesc(learnerId);
    }

    public LearningSession close(String sessionId) {
        LearningSession session = get(sessionId);
        session.setStatus("CLOSED");
        session.setClosedAt(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    public List<ChatHistory> history(String sessionId) {
        get(sessionId);
        return chatHistoryRepository.findByConversationIdOrderByIdAsc(sessionId);
    }

    public void clearMemory(String sessionId) {
        get(sessionId);
        chatMemory.clear(sessionId);
    }
}
