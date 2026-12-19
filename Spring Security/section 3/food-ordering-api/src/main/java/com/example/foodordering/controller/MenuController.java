package com.example.foodordering.controller;

import com.example.foodordering.entity.MenuItem;
import com.example.foodordering.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // PUBLIC: anyone can browse the menu without logging in
    @GetMapping
    public List<MenuItem> getMenu() {
        return menuService.getAll();
    }
}
