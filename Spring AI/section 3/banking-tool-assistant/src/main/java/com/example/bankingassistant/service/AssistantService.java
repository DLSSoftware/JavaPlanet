package com.example.bankingassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AssistantService {

    private static final String SYSTEM_TEXT = """
            You are a careful banking and transaction assistant.
            Always use the available tools for balances, transactions, transfers and currency conversion.
            Never guess account data or numbers.
            For a transfer, first call transferMoney with confirmed=false. Call it with confirmed=true
            only if the user's message clearly confirms that exact transfer.
            If a tool reports a failure, explain it to the user in simple words.
            """;

    private final ChatClient chatClient;

    public AssistantService(ChatClient.Builder builder, BankingTools bankingTools) {
        // Registering the tools object makes every @Tool method visible to the model
        this.chatClient = builder
                .defaultSystem(SYSTEM_TEXT)
                .defaultTools(bankingTools)
                .build();
    }

    public String chat(String message) {
        return chatClient.prompt()
                .user(message == null ? "" : message)
                .call()
                .content();
    }
}
