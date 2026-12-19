package com.example.productapi.controller;

import com.example.productapi.entity.Product;
import com.example.productapi.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// URI versioning: /api/v1/products  (deprecated, kept for existing clients)
@RestController
@RequestMapping("/api/v1/products")
public class ProductV1Controller {

    private static final String WARNING = "API v1 is deprecated. Please migrate to /api/v2/products";

    private final ProductService productService;

    public ProductV1Controller(ProductService productService) {
        this.productService = productService;
    }

    // POST /api/v1/products
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProduct(@Valid @RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("X-API-Warning", WARNING)
                .body(productService.toV1(productService.createProduct(product)));
    }

    // GET /api/v1/products  (plain list)
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllProducts() {
        List<Map<String, Object>> body = productService.getAllProducts().stream()
                .map(productService::toV1)
                .toList();
        return ResponseEntity.ok().header("X-API-Warning", WARNING).body(body);
    }

    // GET /api/v1/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header("X-API-Warning", WARNING)
                .body(productService.toV1(productService.getProductById(id)));
    }

    // PUT /api/v1/products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(@PathVariable Long id,
                                                             @Valid @RequestBody Product product) {
        return ResponseEntity.ok()
                .header("X-API-Warning", WARNING)
                .body(productService.toV1(productService.updateProduct(id, product)));
    }

    // DELETE /api/v1/products/{id}  (v1 returns 200 with a message)
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Product deleted successfully with id " + id);
        return ResponseEntity.ok().header("X-API-Warning", WARNING).body(body);
    }
}
