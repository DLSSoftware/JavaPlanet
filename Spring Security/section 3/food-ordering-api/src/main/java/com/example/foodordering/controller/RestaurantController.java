package com.example.foodordering.controller;

import com.example.foodordering.entity.FoodOrder;
import com.example.foodordering.entity.MenuItem;
import com.example.foodordering.service.MenuService;
import com.example.foodordering.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/restaurant")   // role RESTAURANT only
public class RestaurantController {

    private final MenuService menuService;
    private final OrderService orderService;

    public RestaurantController(MenuService menuService, OrderService orderService) {
        this.menuService = menuService;
        this.orderService = orderService;
    }

    public record MenuItemRequest(
            @NotBlank String name,
            @NotNull @Positive BigDecimal price) {
    }

    @PostMapping("/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem addMenuItem(Authentication authentication, @Valid @RequestBody MenuItemRequest request) {
        return menuService.addItem(authentication.getName(), request.name(), request.price());
    }

    @GetMapping("/orders")
    public List<FoodOrder> myOrders(Authentication authentication) {
        return orderService.getRestaurantOrders(authentication.getName());
    }

    @PutMapping("/orders/{id}/accept")
    public FoodOrder accept(Authentication authentication, @PathVariable Long id) {
        return orderService.acceptOrder(authentication.getName(), id);
    }
}
