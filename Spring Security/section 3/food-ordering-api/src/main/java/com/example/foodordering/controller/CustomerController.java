package com.example.foodordering.controller;

import com.example.foodordering.entity.FoodOrder;
import com.example.foodordering.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")   // role CUSTOMER only
public class CustomerController {

    private final OrderService orderService;

    public CustomerController(OrderService orderService) {
        this.orderService = orderService;
    }

    public record PlaceOrderRequest(
            @NotNull Long menuItemId,
            @NotNull @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodOrder placeOrder(Authentication authentication, @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(authentication.getName(), request.menuItemId(), request.quantity());
    }

    @GetMapping("/orders")
    public List<FoodOrder> myOrders(Authentication authentication) {
        return orderService.getCustomerOrders(authentication.getName());
    }
}
