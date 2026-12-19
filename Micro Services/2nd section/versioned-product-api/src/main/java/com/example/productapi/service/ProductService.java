package com.example.productapi.service;

import com.example.productapi.entity.Product;
import com.example.productapi.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ======================= Business operations =======================

    public Product createProduct(Product product) {
        if (productRepository.existsByName(product.getName())) {
            throw new DuplicateResourceException("Product already exists with name '" + product.getName() + "'");
        }
        product.setId(null);
        product.setCreatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);

        if (productRepository.existsByNameAndIdNot(updated.getName(), id)) {
            throw new DuplicateResourceException("Product already exists with name '" + updated.getName() + "'");
        }

        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        productRepository.delete(getProductById(id));
    }

    // quantity can be positive (add stock) or negative (remove stock)
    public Product updateStock(Long id, int quantity) {
        Product product = getProductById(id);
        int newStock = product.getStock() + quantity;
        if (newStock < 0) {
            throw new InvalidRequestException("Stock cannot be negative. Current stock: " + product.getStock());
        }
        product.setStock(newStock);
        return productRepository.save(product);
    }

    // ======================= Response shapes per API version =======================

    // Version 1: small response, the original contract
    public Map<String, Object> toV1(Product product) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", product.getId());
        response.put("name", product.getName());
        response.put("category", product.getCategory());
        response.put("price", product.getPrice());
        return response;
    }

    // Version 2: renamed field (productName) and new fields (currency, stock, availability, createdAt)
    public Map<String, Object> toV2(Product product) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", product.getId());
        response.put("productName", product.getName());
        response.put("category", product.getCategory());
        response.put("price", product.getPrice());
        response.put("currency", "INR");
        response.put("stock", product.getStock());
        response.put("availability", product.getStock() > 0 ? "IN_STOCK" : "OUT_OF_STOCK");
        response.put("createdAt", product.getCreatedAt());
        return response;
    }

    // Version 2 list: paginated (a breaking change compared to version 1, which returns a plain list)
    public Map<String, Object> getProductsPageV2(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("page must be 0 or more and size must be between 1 and 100");
        }

        Page<Product> result = productRepository.findAll(PageRequest.of(page, size, Sort.by("id")));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", result.getContent().stream().map(this::toV2).toList());
        response.put("page", result.getNumber());
        response.put("size", result.getSize());
        response.put("totalElements", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        return response;
    }

    // Used when the version comes from a header, a request parameter or the Accept header
    public Map<String, Object> toVersionedResponse(Product product, String version) {
        String normalized = version.toLowerCase().startsWith("v") ? version.substring(1) : version;
        return switch (normalized) {
            case "1" -> toV1(product);
            case "2" -> toV2(product);
            default -> throw new InvalidRequestException(
                    "Unsupported API version '" + version + "'. Supported versions: 1, 2");
        };
    }
}
