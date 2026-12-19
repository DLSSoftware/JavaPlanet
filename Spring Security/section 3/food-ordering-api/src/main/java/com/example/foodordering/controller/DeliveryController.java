package com.example.foodordering.controller;

import com.example.foodordering.entity.FoodOrder;
import com.example.foodordering.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")   // role DELIVERY only
public class DeliveryController {

    private final OrderService orderService;

    public DeliveryController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders/available")
    public List<FoodOrder> available() {
        return orderService.getAvailableForDelivery();
    }

    @PutMapping("/orders/{id}/pickup")
    public FoodOrder pickUp(Authentication authentication, @PathVariable Long id) {
        return orderService.pickUpOrder(authentication.getName(), id);
    }

    @PutMapping("/orders/{id}/deliver")
    public FoodOrder deliver(Authentication authentication, @PathVariable Long id) {
        return orderService.deliverOrder(authentication.getName(), id);
    }
}
