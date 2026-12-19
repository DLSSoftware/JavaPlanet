package com.example.personalassistant.service;

import com.example.personalassistant.entity.ChatMessage;
import com.example.personalassistant.entity.Task;
import com.example.personalassistant.repository.ChatMessageRepository;
import com.example.personalassistant.repository.TaskRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class AssistantService {

    private final ChatClient chatClient;
    private final ChatMessageRepository chatMessageRepository;
    private final TaskRepository taskRepository;

    // Spring AI auto-configures ChatClient.Builder from application.properties
    public AssistantService(ChatClient.Builder builder,
                            ChatMessageRepository chatMessageRepository,
                            TaskRepository taskRepository) {
        this.chatClient = builder
                .defaultSystem("You are Jarvis, a friendly and concise personal assistant. "
                        + "Help the user with planning, reminders, ideas and everyday questions.")
                .build();
        this.chatMessageRepository = chatMessageRepository;
        this.taskRepository = taskRepository;
    }

    // 1) Chat with memory: previous messages are loaded from MySQL and sent with the new question
    public String chat(String sessionId, String userText) {
        List<ChatMessage> history =
                new ArrayList<>(chatMessageRepository.findTop10BySessionIdOrderByIdDesc(sessionId));
        Collections.reverse(history);

        List<Message> previous = new ArrayList<>();
        for (ChatMessage m : history) {
            if ("USER".equals(m.getRole())) {
                previous.add(new UserMessage(m.getContent()));
            } else {
                previous.add(new AssistantMessage(m.getContent()));
            }
        }

        String reply = chatClient.prompt()
                .messages(previous)
                .user(userText)
                .call()
                .content();

        chatMessageRepository.save(new ChatMessage(sessionId, "USER", userText));
        chatMessageRepository.save(new ChatMessage(sessionId, "ASSISTANT", reply));
        return reply;
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByIdAsc(sessionId);
    }

    // 2) Prompt template: pending tasks from MySQL are turned into a daily plan by the model
    public String planMyDay() {
        List<Task> pending = taskRepository.findByCompletedFalseOrderByDueDateAsc();
        if (pending.isEmpty()) {
            return "You have no pending tasks. Enjoy your day!";
        }

        StringBuilder sb = new StringBuilder();
        for (Task t : pending) {
            sb.append("- ").append(t.getTitle())
              .append(" (priority: ").append(t.getPriority())
              .append(", due: ").append(t.getDueDate()).append(")\n");
        }

        return chatClient.prompt()
                .user(u -> u.text("Here are my pending tasks:\n{tasks}\n"
                        + "Create a short, realistic plan for today. Put HIGH priority items first.")
                        .param("tasks", sb.toString()))
                .call()
                .content();
    }
}
