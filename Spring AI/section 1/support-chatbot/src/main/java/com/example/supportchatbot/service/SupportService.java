package com.example.supportchatbot.service;

import com.example.supportchatbot.entity.Ticket;
import com.example.supportchatbot.repository.TicketRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SupportService {

    // Structured output: Spring AI converts the AI's JSON reply into this record
    public record TicketAnalysis(String category, String priority, String sentiment, String suggestedReply) {
    }

    private final ChatModel chatModel;          // low-level API
    private final ChatClient chatClient;        // high-level fluent API
    private final TicketRepository ticketRepository;

    // Both ChatModel and ChatClient.Builder are auto-configured by the OpenAI starter
    public SupportService(ChatModel chatModel,
                          ChatClient.Builder builder,
                          TicketRepository ticketRepository) {
        this.chatModel = chatModel;
        this.chatClient = builder.build();
        this.ticketRepository = ticketRepository;
    }

    // 1) ChatModel API: we build the Prompt ourselves and read the full ChatResponse
    public Map<String, Object> askWithChatModel(String message) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("You are a polite customer support agent for ShopEasy, an online store. "
                        + "Keep answers short and helpful."),
                new UserMessage(message)));

        ChatResponse response = chatModel.call(prompt);

        String reply = response.getResult().getOutput().getText();
        Usage usage = response.getMetadata().getUsage();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("api", "ChatModel");
        result.put("model", response.getMetadata().getModel());
        result.put("reply", reply);
        result.put("promptTokens", usage.getPromptTokens());
        result.put("completionTokens", usage.getCompletionTokens());
        result.put("totalTokens", usage.getTotalTokens());
        return result;
    }

    // 2) ChatClient API: fluent calls with a system template and parameters
    public Map<String, Object> askWithChatClient(String customerName, String message) {
        String reply = chatClient.prompt()
                .system(s -> s.text("You are a polite customer support agent for {company}. "
                                + "The customer's name is {name}. Greet them by name and keep the answer short.")
                        .param("company", "ShopEasy")
                        .param("name", customerName))
                .user(message)
                .call()
                .content();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("api", "ChatClient");
        result.put("customerName", customerName);
        result.put("reply", reply);
        return result;
    }

    // 3) ChatClient structured output: the AI classifies the complaint and a ticket is saved in MySQL
    public Ticket createTicket(String customerName, String message) {
        TicketAnalysis analysis = chatClient.prompt()
                .system("You analyse customer support messages. "
                        + "category must be one of BILLING, TECHNICAL, DELIVERY, ACCOUNT, OTHER. "
                        + "priority must be one of HIGH, MEDIUM, LOW. "
                        + "sentiment must be one of POSITIVE, NEUTRAL, NEGATIVE. "
                        + "suggestedReply is a short, polite reply to the customer.")
                .user(message)
                .call()
                .entity(TicketAnalysis.class);

        Ticket ticket = new Ticket();
        ticket.setCustomerName(customerName);
        ticket.setMessage(message);
        ticket.setCategory(analysis.category());
        ticket.setPriority(analysis.priority());
        ticket.setSentiment(analysis.sentiment());
        ticket.setSuggestedReply(analysis.suggestedReply());
        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAllByOrderByIdDesc();
    }

    public List<Ticket> getTicketsByPriority(String priority) {
        return ticketRepository.findByPriorityOrderByIdDesc(priority.toUpperCase());
    }

    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with id " + id));
    }
}
