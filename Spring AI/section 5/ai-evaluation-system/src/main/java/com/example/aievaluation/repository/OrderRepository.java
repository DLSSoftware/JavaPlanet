package com.example.aievaluation.repository;

import com.example.aievaluation.entity.CustomerOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    Optional<CustomerOrder> findByOrderId(String orderId);

    boolean existsByOrderId(String orderId);
}
