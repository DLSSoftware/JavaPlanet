package com.example.ordertesting;

import com.example.ordertesting.entity.CustomerOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class OrderApiIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldRunCompleteOrderLifecycle() {
        // 1. Create
        CustomerOrder request = new CustomerOrder(null, "Ravi", "Laptop", 1, 500.0, null);
        ResponseEntity<CustomerOrder> created =
                restTemplate.postForEntity("/api/orders", request, CustomerOrder.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().getStatus()).isEqualTo("CREATED");
        Long id = created.getBody().getId();

        // 2. Read
        ResponseEntity<CustomerOrder> fetched =
                restTemplate.getForEntity("/api/orders/" + id, CustomerOrder.class);
        assertThat(fetched.getBody().getCustomerName()).isEqualTo("Ravi");

        // 3. Update status
        ResponseEntity<CustomerOrder> updated = restTemplate.exchange(
                "/api/orders/" + id + "/status?status=SHIPPED",
                HttpMethod.PUT, null, CustomerOrder.class);
        assertThat(updated.getBody().getStatus()).isEqualTo("SHIPPED");

        // 4. Delete, then confirm 404
        restTemplate.delete("/api/orders/" + id);
        ResponseEntity<String> missing = restTemplate.getForEntity("/api/orders/" + id, String.class);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
