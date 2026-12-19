package com.example.voicesupport.service;

import com.example.voicesupport.entity.CustomerOrder;
import com.example.voicesupport.entity.FaqEntry;
import com.example.voicesupport.repository.CustomerOrderRepository;
import com.example.voicesupport.repository.FaqEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** The knowledge the support assistant answers from: FAQs and the customer's orders. */
@Service
public class SupportDataService {

    private final FaqEntryRepository faqRepository;
    private final CustomerOrderRepository orderRepository;

    public SupportDataService(FaqEntryRepository faqRepository, CustomerOrderRepository orderRepository) {
        this.faqRepository = faqRepository;
        this.orderRepository = orderRepository;
    }

    public List<FaqEntry> faqs() {
        return faqRepository.findAll();
    }

    public FaqEntry addFaq(String topic, String answer) {
        if (topic == null || topic.isBlank() || answer == null || answer.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Topic and answer are required");
        }
        return faqRepository.save(new FaqEntry(topic.trim(), answer.trim()));
    }

    public List<CustomerOrder> orders(String customerId) {
        return orderRepository.findTop5ByCustomerIdOrderByIdDesc(customerId);
    }
}
