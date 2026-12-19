package com.example.orderservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@SpringBootApplication
public class OrderServiceApplication {

    // The service that PRODUCES a topic creates it: 3 partitions, 1 replica (single local broker)
    @Bean
    public NewTopic orderCreatedTopic(@Value("${app.topics.order-created}") String topicName) {
        return TopicBuilder.name(topicName).partitions(3).replicas(1).build();
    }

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
