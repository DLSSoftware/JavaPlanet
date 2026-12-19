package com.example.voicesupport.repository;

import com.example.voicesupport.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findTop5ByCustomerIdOrderByIdDesc(String customerId);
}
