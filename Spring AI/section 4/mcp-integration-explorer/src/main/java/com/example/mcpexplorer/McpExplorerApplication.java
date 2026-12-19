package com.example.mcpexplorer;

import com.example.mcpexplorer.service.McpExplorerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpExplorerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpExplorerApplication.class, args);
    }

    // Loads two sample MCP servers (with tools, a resource and a prompt) on first start
    @Bean
    CommandLineRunner seedData(McpExplorerService service) {
        return args -> service.seedSampleData();
    }
}
