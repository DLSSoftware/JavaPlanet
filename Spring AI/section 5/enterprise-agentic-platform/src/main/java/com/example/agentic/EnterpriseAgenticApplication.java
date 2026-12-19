package com.example.agentic;

import com.example.agentic.entity.KnowledgeArticle;
import com.example.agentic.repository.KnowledgeArticleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EnterpriseAgenticApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseAgenticApplication.class, args);
    }

    // Loads a few company documents the first time the application runs
    @Bean
    CommandLineRunner loadKnowledge(KnowledgeArticleRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(article("Leave Policy", "HR",
                    "Every employee gets 24 paid leave days per year. Leave must be applied in the HR portal "
                            + "at least 3 working days in advance. Unused leave up to 10 days can be carried "
                            + "forward to the next year."));
            repository.save(article("VPN Setup Guide", "IT",
                    "Install the company VPN client from the IT portal and sign in with your company single "
                            + "sign-on account. Approve the multi-factor prompt on your phone. If the prompt "
                            + "does not arrive, raise an IT ticket for the helpdesk."));
            repository.save(article("Expense Reimbursement", "Finance",
                    "Submit expense claims within 30 days with original receipts. The reporting manager "
                            + "approves the claim and Finance pays it in the next payroll cycle. Claims above "
                            + "50000 rupees need director approval."));
            repository.save(article("Laptop Request Process", "IT",
                    "New or replacement laptops are requested through an IT ticket with the department "
                            + "manager's approval. Delivery takes about 5 working days after approval."));
        };
    }

    private KnowledgeArticle article(String title, String category, String content) {
        KnowledgeArticle article = new KnowledgeArticle();
        article.setTitle(title);
        article.setCategory(category);
        article.setContent(content);
        return article;
    }
}
