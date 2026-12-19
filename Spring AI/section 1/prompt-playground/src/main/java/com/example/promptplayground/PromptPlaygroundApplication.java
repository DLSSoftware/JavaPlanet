package com.example.promptplayground;

import com.example.promptplayground.entity.PromptTemplateEntity;
import com.example.promptplayground.repository.PromptTemplateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PromptPlaygroundApplication {

    public static void main(String[] args) {
        SpringApplication.run(PromptPlaygroundApplication.class, args);
    }

    // Seeds two ready-made templates on first run
    @Bean
    CommandLineRunner seedTemplates(PromptTemplateRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new PromptTemplateEntity(null, "explain-topic",
                        "Explains a topic for a given audience",
                        "You are a friendly teacher who explains concepts in a {tone} tone.",
                        "Explain {topic} to a {audience} in 5 short lines."));
                repository.save(new PromptTemplateEntity(null, "code-review",
                        "Reviews a code snippet",
                        "You are a senior {language} developer. Give a concise review.",
                        "Review this code and list 3 improvements: {code}"));
            }
        };
    }
}
