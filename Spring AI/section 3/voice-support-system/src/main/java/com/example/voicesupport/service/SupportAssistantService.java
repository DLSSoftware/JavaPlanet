package com.example.voicesupport.service;

import com.example.voicesupport.entity.CustomerOrder;
import com.example.voicesupport.entity.FaqEntry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Writes the support answer. The answer is spoken aloud, so it must be short and plain. */
@Service
public class SupportAssistantService {

    private final ChatClient chatClient;
    private final SupportDataService supportDataService;

    public SupportAssistantService(ChatClient.Builder builder, SupportDataService supportDataService) {
        this.chatClient = builder.build();
        this.supportDataService = supportDataService;
    }

    public String reply(String customerId, String customerMessage) {
        StringBuilder context = new StringBuilder();
        context.append("You are a friendly voice customer support agent for the online store ShopEasy.\n");
        context.append("Today's date is ").append(LocalDate.now()).append(".\n");
        context.append("Your answer will be read aloud: use 2 to 4 short sentences, plain words, ")
               .append("no lists, no markdown and no symbols.\n");
        context.append("Answer only from the facts below. If the facts do not cover the question, ")
               .append("say you will connect the customer to a human agent.\n\n");

        context.append("Store information:\n");
        for (FaqEntry faq : supportDataService.faqs()) {
            context.append("- ").append(faq.getTopic()).append(": ").append(faq.getAnswer()).append("\n");
        }

        List<CustomerOrder> orders = supportDataService.orders(customerId);
        context.append("\nOrders of this customer (").append(customerId).append("):\n");
        if (orders.isEmpty()) {
            context.append("- No orders found\n");
        }
        for (CustomerOrder o : orders) {
            context.append("- ").append(o.getOrderNumber()).append(", ").append(o.getItemName())
                   .append(", status ").append(o.getStatus())
                   .append(", expected delivery ").append(o.getExpectedDelivery())
                   .append(", amount ").append(o.getAmount()).append("\n");
        }

        // message objects are sent as plain text, so no template characters can break them
        return chatClient.prompt()
                .messages(new SystemMessage(context.toString()), new UserMessage(customerMessage))
                .call()
                .content();
    }
}
