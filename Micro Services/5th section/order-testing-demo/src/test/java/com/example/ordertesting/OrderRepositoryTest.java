package com.example.ordertesting;

import com.example.ordertesting.entity.CustomerOrder;
import com.example.ordertesting.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class OrderRepositoryTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldSaveAndFindOrdersByStatus() {
        orderRepository.save(new CustomerOrder(null, "Ravi", "Laptop", 1, 500.0, "CREATED"));
        orderRepository.save(new CustomerOrder(null, "Sita", "Phone", 2, 300.0, "SHIPPED"));

        List<CustomerOrder> created = orderRepository.findByStatus("CREATED");

        assertThat(created).hasSize(1);
        assertThat(created.get(0).getCustomerName()).isEqualTo("Ravi");
    }
}
