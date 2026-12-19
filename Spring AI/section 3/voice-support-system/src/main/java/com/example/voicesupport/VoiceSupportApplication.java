package com.example.voicesupport;

import com.example.voicesupport.entity.CustomerOrder;
import com.example.voicesupport.entity.FaqEntry;
import com.example.voicesupport.repository.CustomerOrderRepository;
import com.example.voicesupport.repository.FaqEntryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class VoiceSupportApplication {

    public static void main(String[] args) {
        SpringApplication.run(VoiceSupportApplication.class, args);
    }

    // Loads demo FAQs and orders the first time the app starts
    @Bean
    CommandLineRunner seedData(FaqEntryRepository faqs, CustomerOrderRepository orders) {
        return args -> {
            if (faqs.count() == 0) {
                faqs.save(new FaqEntry("Return policy", "Items can be returned within 7 days of delivery if they are unused and in the original packaging."));
                faqs.save(new FaqEntry("Refund time", "Refunds are issued within 5 to 7 business days after we receive the returned item."));
                faqs.save(new FaqEntry("Shipping", "Standard delivery takes 3 to 5 business days. Shipping is free for orders above 999 rupees."));
                faqs.save(new FaqEntry("Payment methods", "We accept credit and debit cards, UPI, net banking and cash on delivery."));
                faqs.save(new FaqEntry("Order cancellation", "An order can be cancelled any time before it is shipped."));
                faqs.save(new FaqEntry("Support hours", "Our support team is available from 9 AM to 9 PM, Monday to Saturday."));
            }
            if (orders.count() == 0) {
                orders.save(new CustomerOrder("ORD5001", "CUST101", "Wireless Headphones", "SHIPPED", LocalDate.now().plusDays(2), new BigDecimal("2499.00")));
                orders.save(new CustomerOrder("ORD5002", "CUST101", "Smart Watch", "PROCESSING", LocalDate.now().plusDays(5), new BigDecimal("4999.00")));
                orders.save(new CustomerOrder("ORD6001", "CUST102", "Laptop Stand", "DELIVERED", LocalDate.now().minusDays(3), new BigDecimal("1299.00")));
            }
        };
    }
}
