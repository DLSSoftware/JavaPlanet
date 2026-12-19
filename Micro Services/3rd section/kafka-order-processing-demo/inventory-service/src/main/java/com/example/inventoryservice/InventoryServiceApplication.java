package com.example.inventoryservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@SpringBootApplication
public class InventoryServiceApplication {

    // inventory-service PRODUCES the result topic, so it creates it
    @Bean
    public NewTopic inventoryResultTopic(@Value("${app.topics.inventory-result}") String topicName) {
        return TopicBuilder.name(topicName).partitions(3).replicas(1).build();
    }

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
