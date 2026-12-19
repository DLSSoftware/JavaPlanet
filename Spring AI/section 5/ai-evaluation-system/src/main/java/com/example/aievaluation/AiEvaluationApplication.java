package com.example.aievaluation;

import com.example.aievaluation.entity.CustomerOrder;
import com.example.aievaluation.entity.KnowledgeDocument;
import com.example.aievaluation.entity.TestCase;
import com.example.aievaluation.repository.KnowledgeDocumentRepository;
import com.example.aievaluation.repository.OrderRepository;
import com.example.aievaluation.repository.TestCaseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AiEvaluationApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiEvaluationApplication.class, args);
    }

    /** Loads demo documents, orders and test cases the first time the application starts. */
    @Bean
    public CommandLineRunner seedData(KnowledgeDocumentRepository documents,
                                      OrderRepository orders,
                                      TestCaseRepository testCases) {
        return args -> {
            if (documents.count() == 0) {
                documents.save(new KnowledgeDocument("Refund Policy",
                        "Customers can request a refund within 30 days of delivery. Refunds are processed within 7 business days."));
                documents.save(new KnowledgeDocument("Shipping Policy",
                        "Standard shipping takes 5 to 7 business days. Express shipping takes 2 days and costs 250 INR."));
                documents.save(new KnowledgeDocument("Warranty Policy",
                        "All electronics carry a 12 month warranty from the date of purchase. Accidental damage is not covered."));
            }
            if (orders.count() == 0) {
                orders.save(new CustomerOrder("ORD-1001", "SHIPPED", 2499.0, null));
                orders.save(new CustomerOrder("ORD-1002", "DELIVERED", 1299.0, 10));
                orders.save(new CustomerOrder("ORD-1003", "DELIVERED", 5999.0, 45));
            }
            if (testCases.count() == 0) {
                // LLM tests
                testCases.save(new TestCase("Capital of France", "LLM",
                        "What is the capital of France?", "Paris is the capital of France.",
                        "Paris", null, null));
                testCases.save(new TestCase("Spring Boot build tools", "LLM",
                        "Which two build tools are commonly used to create a Spring Boot project?",
                        "Maven and Gradle.", "Maven,Gradle", null, null));
                testCases.save(new TestCase("Percentage calculation", "LLM",
                        "What is 15 percent of 200?", "15 percent of 200 is 30.", "30", null, null));
                // RAG tests
                testCases.save(new TestCase("Refund window", "RAG",
                        "How many days do customers have to request a refund?",
                        "Customers can request a refund within 30 days of delivery.",
                        "30", "Refund Policy", null));
                testCases.save(new TestCase("Express shipping cost", "RAG",
                        "How much does express shipping cost?",
                        "Express shipping costs 250 INR and takes 2 days.",
                        "250", "Shipping Policy", null));
                testCases.save(new TestCase("Accidental damage warranty", "RAG",
                        "Is accidental damage covered under the warranty?",
                        "No, accidental damage is not covered by the warranty.",
                        "not", "Warranty Policy", null));
                // Agent tests
                testCases.save(new TestCase("Order status lookup", "AGENT",
                        "Where is my order ORD-1001?",
                        "Order ORD-1001 has been shipped.",
                        "shipped", null, "getOrderStatus"));
                testCases.save(new TestCase("Refund eligible order", "AGENT",
                        "Can I get a refund for order ORD-1002?",
                        "Yes, order ORD-1002 is eligible for a refund because it was delivered 10 days ago.",
                        "eligible", null, "checkRefundEligibility"));
                testCases.save(new TestCase("Refund expired order", "AGENT",
                        "Can I get a refund for order ORD-1003?",
                        "No, order ORD-1003 is not eligible because it was delivered 45 days ago, beyond the 30 day window.",
                        null, null, "checkRefundEligibility"));
            }
        };
    }
}
