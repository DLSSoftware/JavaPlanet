package com.example.inventoryservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

// Declarative REST client: only an interface, Spring creates the implementation at runtime.
// Each method is mapped to an endpoint of product-service using normal Spring MVC annotations.
@FeignClient(name = "product-service", url = "${product.service.url}")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    Map<String, Object> getProductById(@PathVariable("id") Long id);

    @GetMapping("/api/products")
    List<Map<String, Object>> getAllProducts();

    @PostMapping("/api/products")
    Map<String, Object> createProduct(@RequestBody Map<String, Object> product);
}
