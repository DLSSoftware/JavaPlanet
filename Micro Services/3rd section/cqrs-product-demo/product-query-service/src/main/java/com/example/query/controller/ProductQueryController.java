package com.example.query.controller;

import com.example.query.entity.ProductView;
import com.example.query.service.ProductQueryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queries/products")
public class ProductQueryController {

    private final ProductQueryService productQueryService;

    public ProductQueryController(ProductQueryService productQueryService) {
        this.productQueryService = productQueryService;
    }

    @GetMapping
    public List<ProductView> getAll() {
        return productQueryService.getAll();
    }

    @GetMapping("/{id}")
    public ProductView getById(@PathVariable Long id) {
        return productQueryService.getById(id);
    }

    @GetMapping("/category/{category}")
    public List<ProductView> getByCategory(@PathVariable String category) {
        return productQueryService.getByCategory(category);
    }

    @GetMapping("/search")
    public List<ProductView> search(@RequestParam String name) {
        return productQueryService.search(name);
    }

    @GetMapping("/availability/{status}")
    public List<ProductView> getByAvailability(@PathVariable String status) {
        return productQueryService.getByAvailability(status);
    }
}
