package com.example.query.controller;

import com.example.query.entity.ProductView;
import com.example.query.service.ProductQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Internal endpoints called ONLY by the command service to keep the read model up to date
@RestController
@RequestMapping("/internal/sync/products")
public class ProductSyncController {

    private final ProductQueryService productQueryService;

    public ProductSyncController(ProductQueryService productQueryService) {
        this.productQueryService = productQueryService;
    }

    @PutMapping
    public ResponseEntity<Void> upsert(@RequestBody ProductView view) {
        productQueryService.upsert(view);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        productQueryService.remove(id);
        return ResponseEntity.ok().build();
    }
}
