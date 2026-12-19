package com.example.aievaluation.service;

import com.example.aievaluation.entity.KnowledgeDocument;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** The three AI systems under test: a plain LLM, a RAG assistant and a tool-calling agent. */
@Service
public class AiSystemService {

    public record RagAnswer(String answer, List<String> retrievedTitles, String context) {
    }

    public record AgentAnswer(String answer, List<String> toolCalls) {
    }

    private static final String LLM_SYSTEM = """
            You are a helpful assistant. Answer accurately in one or two short sentences.
            """;

    private static final String RAG_SYSTEM = """
            You are a company support assistant.
            Answer ONLY from the CONTEXT in the user message.
            If the context does not contain the answer, say that you do not have that information.
            Keep the answer short.
            """;

    private static final String RAG_USER = """
            CONTEXT:
            {context}

            QUESTION:
            {question}
            """;

    private static final String AGENT_SYSTEM = """
            You are an order support agent.
            Always use the available tools to look up order details. Never guess order data.
            Answer in one or two short sentences based on the tool results.
            """;

    private static final String QUESTION_ONLY = "{question}";

    private final ChatClient chatClient;
    private final DocumentService documentService;
    private final OrderTools orderTools;

    public AiSystemService(ChatClient.Builder chatClientBuilder,
                           DocumentService documentService,
                           OrderTools orderTools) {
        this.chatClient = chatClientBuilder.build();
        this.documentService = documentService;
        this.orderTools = orderTools;
    }

    public String askLlm(String question) {
        requireQuestion(question);
        return safely(() -> chatClient.prompt()
                .system(LLM_SYSTEM)
                .user(u -> u.text(QUESTION_ONLY).param("question", question))
                .call()
                .content());
    }

    public RagAnswer askRag(String question) {
        requireQuestion(question);
        List<KnowledgeDocument> documents = documentService.findRelevant(question);
        String context = documents.isEmpty()
                ? "(no documents found)"
                : documents.stream()
                    .map(d -> "[" + d.getTitle() + "] " + d.getContent())
                    .collect(Collectors.joining("\n"));
        String answer = safely(() -> chatClient.prompt()
                .system(RAG_SYSTEM)
                .user(u -> u.text(RAG_USER)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content());
        List<String> titles = documents.stream().map(KnowledgeDocument::getTitle).collect(Collectors.toList());
        return new RagAnswer(answer, titles, context);
    }

    /** Synchronized because tool calls are recorded in one shared list. */
    public synchronized AgentAnswer askAgent(String question) {
        requireQuestion(question);
        orderTools.clearCalls();
        String answer = safely(() -> chatClient.prompt()
                .system(AGENT_SYSTEM)
                .user(u -> u.text(QUESTION_ONLY).param("question", question))
                .tools(orderTools)
                .call()
                .content());
        return new AgentAnswer(answer, orderTools.recordedCalls());
    }

    private void requireQuestion(String question) {
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
    }

    private String safely(Supplier<String> call) {
        try {
            return call.get();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "AI provider call failed. Check OPENAI_API_KEY. Details: " + ex.getMessage());
        }
    }
}
