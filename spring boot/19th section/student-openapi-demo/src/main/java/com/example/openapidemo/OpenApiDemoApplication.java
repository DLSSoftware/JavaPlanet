package com.example.openapidemo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// General information shown at the top of the OpenAPI document and Swagger UI
@OpenAPIDefinition(
        info = @Info(
                title = "Student REST API",
                version = "1.0",
                description = "REST API to create, read, update, search and delete students",
                contact = @Contact(name = "Student API Team", email = "support@example.com")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local server")
)
@SpringBootApplication
public class OpenApiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenApiDemoApplication.class, args);
    }
}
