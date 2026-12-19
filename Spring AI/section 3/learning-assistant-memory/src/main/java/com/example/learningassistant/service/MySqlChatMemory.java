package com.example.learningassistant.service;

import com.example.learningassistant.entity.ChatHistory;
import com.example.learningassistant.repository.ChatHistoryRepository;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Our own ChatMemory implementation. Spring AI calls add/get/clear;
 * we keep the messages in MySQL so memory survives restarts.
 * get() returns only the latest 10 messages (a sliding window).
 */
@Service
public class MySqlChatMemory implements ChatMemory {

    private final ChatHistoryRepository chatHistoryRepository;

    public MySqlChatMemory(ChatHistoryRepository chatHistoryRepository) {
        this.chatHistoryRepository = chatHistoryRepository;
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        for (Message message : messages) {
            if (message.getMessageType() == MessageType.USER
                    || message.getMessageType() == MessageType.ASSISTANT) {
                chatHistoryRepository.save(new ChatHistory(
                        conversationId, message.getMessageType().name(), message.getText()));
            }
        }
    }

    @Override
    public List<Message> get(String conversationId) {
        List<ChatHistory> latest =
                new ArrayList<>(chatHistoryRepository.findTop10ByConversationIdOrderByIdDesc(conversationId));
        Collections.reverse(latest); // oldest -> newest

        List<Message> messages = new ArrayList<>();
        for (ChatHistory row : latest) {
            if ("USER".equals(row.getRole())) {
                messages.add(new UserMessage(row.getContent()));
            } else {
                messages.add(new AssistantMessage(row.getContent()));
            }
        }
        return messages;
    }

    @Override
    public void clear(String conversationId) {
        chatHistoryRepository.deleteByConversationId(conversationId);
    }
}
