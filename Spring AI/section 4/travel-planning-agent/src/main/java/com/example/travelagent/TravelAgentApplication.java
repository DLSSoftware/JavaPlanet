package com.example.travelagent;

import com.example.travelagent.service.TravelToolService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TravelAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelAgentApplication.class, args);
    }

    // Loads sample destinations, flights and hotels on first start
    @Bean
    CommandLineRunner seedData(TravelToolService toolService) {
        return args -> toolService.seedSampleData();
    }
}
