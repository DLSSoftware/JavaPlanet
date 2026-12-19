package com.example.learningassistant.service;

import com.example.learningassistant.entity.Learner;
import com.example.learningassistant.entity.LearningSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LearningAssistantService {

    private static final String SYSTEM_TEXT = """
            You are a friendly, personalized AI learning assistant.
            Learner name: {name}
            Learner level: {level}
            Learning goal: {goal}
            Preferred style: {style}
            Adapt every answer to this learner. Use the earlier messages of this
            session to avoid repeating yourself and to build on what was already taught.
            """;

    private final ChatClient chatClient;
    private final LearningSessionService sessionService;
    private final LearnerService learnerService;

    public LearningAssistantService(ChatClient.Builder builder,
                                    MySqlChatMemory chatMemory,
                                    LearningSessionService sessionService,
                                    LearnerService learnerService) {
        // The advisor loads the last messages before each call and saves the new ones after it
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        this.sessionService = sessionService;
        this.learnerService = learnerService;
    }

    public String chat(String sessionId, String message) {
        LearningSession session = sessionService.get(sessionId);
        if (!"ACTIVE".equals(session.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session is closed. Start a new session.");
        }
        Learner learner = learnerService.get(session.getLearnerId());

        return chatClient.prompt()
                .system(s -> s.text(SYSTEM_TEXT)
                        .param("name", learner.getName())
                        .param("level", learner.getLevel())
                        .param("goal", learner.getGoal())
                        .param("style", learner.getPreferredStyle()))
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();
    }
}
