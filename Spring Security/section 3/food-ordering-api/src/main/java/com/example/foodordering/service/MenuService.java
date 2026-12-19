package com.example.foodordering.service;

import com.example.foodordering.entity.MenuItem;
import com.example.foodordering.entity.User;
import com.example.foodordering.repository.MenuItemRepository;
import com.example.foodordering.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    public MenuService(MenuItemRepository menuItemRepository, UserRepository userRepository) {
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public MenuItem addItem(String restaurantEmail, String name, BigDecimal price) {
        User restaurant = userRepository.findByEmail(restaurantEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        MenuItem item = new MenuItem();
        item.setName(name);
        item.setPrice(price);
        item.setRestaurant(restaurant);
        return menuItemRepository.save(item);
    }
}
