package com.example.shopsecurity.repository;

import com.example.shopsecurity.entity.ShopOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {

    List<ShopOrder> findByCustomerUsername(String customerUsername);
}
