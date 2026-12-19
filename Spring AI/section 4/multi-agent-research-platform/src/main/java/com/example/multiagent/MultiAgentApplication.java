package com.example.multiagent;

import com.example.multiagent.service.AgentRegistryService;
import com.example.multiagent.service.ResearchToolService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MultiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiAgentApplication.class, args);
    }

    // Loads the five agents and a sample knowledge base on first start
    @Bean
    CommandLineRunner seedData(AgentRegistryService registryService, ResearchToolService toolService) {
        return args -> {
            registryService.seedAgents();
            toolService.seedKnowledge();
        };
    }
}
