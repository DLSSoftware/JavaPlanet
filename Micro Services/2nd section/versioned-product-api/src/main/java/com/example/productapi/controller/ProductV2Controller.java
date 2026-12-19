package com.example.productapi.controller;

import com.example.productapi.entity.Product;
import com.example.productapi.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// URI versioning: /api/v2/products  (current version)
@RestController
@RequestMapping("/api/v2/products")
public class ProductV2Controller {

    private final ProductService productService;

    public ProductV2Controller(ProductService productService) {
        this.productService = productService;
    }

    // POST /api/v2/products
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProduct(@Valid @RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.toV2(productService.createProduct(product)));
    }

    // GET /api/v2/products?page=0&size=5  (paginated)
    @GetMapping
    public Map<String, Object> getAllProducts(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "5") int size) {
        return productService.getProductsPageV2(page, size);
    }

    // GET /api/v2/products/{id}
    @GetMapping("/{id}")
    public Map<String, Object> getProductById(@PathVariable Long id) {
        return productService.toV2(productService.getProductById(id));
    }

    // PUT /api/v2/products/{id}
    @PutMapping("/{id}")
    public Map<String, Object> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        return productService.toV2(productService.updateProduct(id, product));
    }

    // PATCH /api/v2/products/{id}/stock?quantity=-3  (new in v2)
    @PatchMapping("/{id}/stock")
    public Map<String, Object> updateStock(@PathVariable Long id, @RequestParam int quantity) {
        return productService.toV2(productService.updateStock(id, quantity));
    }

    // DELETE /api/v2/products/{id}  (v2 returns 204 No Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
