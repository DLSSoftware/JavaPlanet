package com.example.query.service;

import com.example.query.entity.ProductView;
import com.example.query.repository.ProductViewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// Handles QUERIES only (read). Also applies changes pushed from the command side.
@Service
public class ProductQueryService {

    private static final Logger log = LoggerFactory.getLogger(ProductQueryService.class);

    private final ProductViewRepository productViewRepository;

    public ProductQueryService(ProductViewRepository productViewRepository) {
        this.productViewRepository = productViewRepository;
    }

    // ---------------- Queries ----------------

    public List<ProductView> getAll() {
        log.info("QUERY: get all products");
        return productViewRepository.findAll();
    }

    public ProductView getById(Long id) {
        log.info("QUERY: get product {}", id);
        return productViewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in read model: " + id));
    }

    public List<ProductView> getByCategory(String category) {
        log.info("QUERY: get products in category {}", category);
        return productViewRepository.findByCategory(category);
    }

    public List<ProductView> search(String name) {
        log.info("QUERY: search products by name '{}'", name);
        return productViewRepository.findByNameContainingIgnoreCase(name);
    }

    public List<ProductView> getByAvailability(String availability) {
        log.info("QUERY: get products with availability {}", availability);
        return productViewRepository.findByAvailability(availability.toUpperCase());
    }

    // ---------------- Read model synchronization ----------------

    public void upsert(ProductView view) {
        view.setAvailability(calculateAvailability(view.getStock()));
        view.setLastSyncedAt(LocalDateTime.now());
        productViewRepository.save(view);
        log.info("SYNC: read model updated for product {}", view.getId());
    }

    public void remove(Long id) {
        productViewRepository.deleteById(id);
        log.info("SYNC: product {} removed from read model", id);
    }

    private String calculateAvailability(Integer stock) {
        if (stock == null || stock <= 0) {
            return "OUT_OF_STOCK";
        }
        return stock <= 10 ? "LOW_STOCK" : "IN_STOCK";
    }
}
