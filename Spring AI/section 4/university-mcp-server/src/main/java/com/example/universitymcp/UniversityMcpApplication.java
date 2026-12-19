package com.example.universitymcp;

import com.example.universitymcp.service.UniversityService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class UniversityMcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(UniversityMcpApplication.class, args);
    }

    // Exposes every @Tool method of UniversityService as an MCP tool
    @Bean
    public ToolCallbackProvider universityTools(UniversityService universityService) {
        return MethodToolCallbackProvider.builder().toolObjects(universityService).build();
    }

    // Loads sample students, courses and enrollments on first start
    @Bean
    CommandLineRunner seedData(UniversityService universityService) {
        return args -> universityService.seedSampleData();
    }
}
