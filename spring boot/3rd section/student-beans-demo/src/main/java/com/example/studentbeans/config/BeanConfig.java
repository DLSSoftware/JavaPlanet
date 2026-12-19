package com.example.studentbeans.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

// @Configuration + @Bean -> manually define a bean (useful for third-party classes)
@Configuration
public class BeanConfig {

    @Bean
    public String appStartedAt() {
        return "Student app started at " + LocalDateTime.now();
    }
}
