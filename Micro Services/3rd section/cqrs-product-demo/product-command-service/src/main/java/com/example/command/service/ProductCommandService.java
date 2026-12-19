package com.example.command.service;

import com.example.command.entity.Product;
import com.example.command.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

// Handles COMMANDS only (create / update / delete). It never serves queries.
@Service
public class ProductCommandService {

    private static final Logger log = LoggerFactory.getLogger(ProductCommandService.class);

    private final ProductRepository productRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${query.service.url}")
    private String queryServiceUrl;

    public ProductCommandService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(Product request) {
        request.setId(null);
        Product saved = productRepository.save(request);
        log.info("COMMAND: product {} created in write database", saved.getId());
        syncToReadModel(saved);
        return saved;
    }

    public Product updateProduct(Long id, Product request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
        existing.setName(request.getName());
        existing.setCategory(request.getCategory());
        existing.setPrice(request.getPrice());
        existing.setStock(request.getStock());
        existing.setDescription(request.getDescription());
        Product saved = productRepository.save(existing);
        log.info("COMMAND: product {} updated in write database", saved.getId());
        syncToReadModel(saved);
        return saved;
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
        productRepository.deleteById(id);
        log.info("COMMAND: product {} deleted from write database", id);
        try {
            restTemplate.delete(queryServiceUrl + "/internal/sync/products/" + id);
        } catch (Exception e) {
            log.warn("Read model could not be updated for delete of product {}: {}", id, e.getMessage());
        }
    }

    // Pushes the change to the read side (eventual consistency).
    // The command still succeeds even if the query service is down.
    // In production this would be an event sent through Kafka / RabbitMQ.
    private void syncToReadModel(Product product) {
        try {
            restTemplate.put(queryServiceUrl + "/internal/sync/products", product);
            log.info("Read model synchronized for product {}", product.getId());
        } catch (Exception e) {
            log.warn("Read model could not be updated for product {}: {}", product.getId(), e.getMessage());
        }
    }
}
