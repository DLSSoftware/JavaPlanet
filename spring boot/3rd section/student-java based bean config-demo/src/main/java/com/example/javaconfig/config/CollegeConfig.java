package com.example.javaconfig.config;

import com.example.javaconfig.model.College;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// @Configuration -> this class holds bean definitions
@Configuration
public class CollegeConfig {

    // @Bean -> the returned object is registered in the Spring container.
    // Bean name = method name ("college"). Change it with @Bean("myName").
    @Bean
    public College college() {
        return new College("ABC Institute of Technology", "Hyderabad", "ABC001");
    }
}
