package com.example.productcatalog.service;

import com.example.productcatalog.entity.Product;
import com.example.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // CREATE: save to MySQL and put the new product into the Redis cache
    @Caching(
        put = @CachePut(value = "product", key = "#result.id"),
        evict = @CacheEvict(value = "productsByCategory", allEntries = true)
    )
    public Product createProduct(Product product) {
        log.info("Saving new product to MySQL: {}", product.getName());
        return productRepository.save(product);
    }

    // READ: the method body runs ONLY on a cache miss
    @Cacheable(value = "product", key = "#id")
    public Product getProductById(Long id) {
        log.info("CACHE MISS -> fetching product {} from MySQL", id);
        simulateSlowQuery();
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    @Cacheable(value = "productsByCategory", key = "#category")
    public List<Product> getProductsByCategory(String category) {
        log.info("CACHE MISS -> fetching category '{}' from MySQL", category);
        simulateSlowQuery();
        return productRepository.findByCategory(category);
    }

    // UPDATE: refresh the cached copy so readers never see stale data
    @Caching(
        put = @CachePut(value = "product", key = "#id"),
        evict = @CacheEvict(value = "productsByCategory", allEntries = true)
    )
    public Product updateProduct(Long id, Product updated) {
        log.info("Updating product {} in MySQL and refreshing Redis", id);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        existing.setDescription(updated.getDescription());
        return productRepository.save(existing);
    }

    // DELETE: remove from MySQL and evict from Redis
    @Caching(evict = {
        @CacheEvict(value = "product", key = "#id"),
        @CacheEvict(value = "productsByCategory", allEntries = true)
    })
    public void deleteProduct(Long id) {
        log.info("Deleting product {} from MySQL and evicting from Redis", id);
        productRepository.deleteById(id);
    }

    // Clears every entry of the "product" cache
    @CacheEvict(value = {"product", "productsByCategory"}, allEntries = true)
    public void clearAllCaches() {
        log.info("All product caches cleared");
    }

    // Makes the database call visibly slow so the cache benefit can be seen in Postman
    private void simulateSlowQuery() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
