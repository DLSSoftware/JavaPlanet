package com.example.foodordering.repository;

import com.example.foodordering.entity.FoodOrder;
import com.example.foodordering.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findByCustomer(User customer);

    List<FoodOrder> findByMenuItemRestaurant(User restaurant);

    List<FoodOrder> findByStatusAndDeliveryPartnerIsNull(String status);
}
