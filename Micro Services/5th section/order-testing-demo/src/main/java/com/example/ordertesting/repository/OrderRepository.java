package com.example.ordertesting.repository;

import com.example.ordertesting.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByStatus(String status);

    List<CustomerOrder> findByCustomerName(String customerName);
}
