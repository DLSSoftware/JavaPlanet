package com.example.travelassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class TravelAssistantService {

    private static final String SYSTEM_TEXT = """
            You are a smart travel booking assistant. Today's date is {today}.
            Always use the available tools to search and to book. Never invent flights, hotels,
            prices or booking references.
            City codes: Hyderabad=HYD, Bangalore=BLR, Delhi=DEL, Mumbai=BOM. For hotels use the city name.
            Book or cancel only when the user clearly asks for it, and always show the booking reference.
            If you need a tool that is not available, tell the user that this feature is currently disabled.
            """;

    private final ChatClient chatClient;
    private final ToolRegistryService toolRegistryService;

    public TravelAssistantService(ChatClient.Builder builder, ToolRegistryService toolRegistryService) {
        this.chatClient = builder.build();
        this.toolRegistryService = toolRegistryService;
    }

    public Map<String, Object> chat(String customerId, String message) {
        // Tools are chosen at request time: only the enabled ones are given to the model
        List<ToolCallback> tools = toolRegistryService.enabledCallbacks();

        String answer = chatClient.prompt()
                .system(s -> s.text(SYSTEM_TEXT).param("today", LocalDate.now().toString()))
                .user(message)
                .toolCallbacks(tools)
                .toolContext(Map.of("customerId", customerId))   // hidden from the model
                .call()
                .content();

        List<String> toolNames = tools.stream().map(t -> t.getToolDefinition().name()).toList();
        return Map.of("customerId", customerId, "availableTools", toolNames, "answer", answer);
    }
}
