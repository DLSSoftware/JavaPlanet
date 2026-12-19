package com.example.pdfrag.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Service;

import com.example.pdfrag.entity.ChatMessage;
import com.example.pdfrag.repository.ChatMessageRepository;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            You are an AI Document Assistant.
            Answer the question using ONLY the context given below.
            If the answer is not in the context, say: "I could not find this in the document."

            CONTEXT:
            %s
            """;

    private final ChatClient chatClient;
    private final SimpleVectorStore vectorStore;
    private final ChatMessageRepository chatMessageRepository;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       SimpleVectorStore vectorStore,
                       ChatMessageRepository chatMessageRepository) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
        this.chatMessageRepository = chatMessageRepository;
    }

    public Map<String, Object> ask(Long documentId, String question) {
        // Retrieve: the 4 most similar chunks from this PDF only
        List<Document> hits = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(4)
                        .filterExpression("documentId == '" + documentId + "'")
                        .build());

        String answer;
        TreeSet<String> pages = new TreeSet<>();

        if (hits.isEmpty()) {
            answer = "I could not find this in the document.";
        } else {
            // Augment: put retrieved chunks into the prompt
            String context = hits.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
            hits.forEach(d -> {
                Object p = d.getMetadata().get("page_number");
                if (p != null) {
                    pages.add(String.valueOf(p));
                }
            });

            // Generate: the LLM answers from the context
            answer = chatClient.prompt()
                    .system(String.format(SYSTEM_PROMPT, context))
                    .user(question)
                    .call()
                    .content();
        }

        chatMessageRepository.save(new ChatMessage(documentId, question, answer));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("documentId", documentId);
        response.put("question", question);
        response.put("answer", answer);
        response.put("sourcePages", pages);
        return response;
    }

    public List<ChatMessage> history(Long documentId) {
        return chatMessageRepository.findByDocumentIdOrderByAskedAtAsc(documentId);
    }
}
