package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductClient productClient;

    public InventoryService(InventoryRepository inventoryRepository, ProductClient productClient) {
        this.inventoryRepository = inventoryRepository;
        this.productClient = productClient;
    }

    // ======================= Local operations =======================

    public List<InventoryItem> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Optional<InventoryItem> getInventoryById(Long id) {
        return inventoryRepository.findById(id);
    }

    public InventoryItem addStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be greater than 0");
        }
        InventoryItem item = findItem(id);
        item.setQuantity(item.getQuantity() + quantity);
        return inventoryRepository.save(item);
    }

    public InventoryItem reduceStock(Long id, int quantity) {
        InventoryItem item = findItem(id);
        if (quantity <= 0 || item.getQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock. Available: " + item.getQuantity());
        }
        item.setQuantity(item.getQuantity() - quantity);
        return inventoryRepository.save(item);
    }

    // ======================= Operations that use the Feign client =======================

    // Create an inventory record for an EXISTING product (the product is validated with Feign GET)
    public InventoryItem createInventory(InventoryItem request) {
        if (request.getProductId() == null || request.getQuantity() == null || request.getQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "productId and a non-negative quantity are required");
        }

        fetchProduct(request.getProductId());

        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Inventory already exists for product id " + request.getProductId());
        }

        request.setId(null);
        return inventoryRepository.save(request);
    }

    // Create a NEW product in product-service (Feign POST) and its inventory record in one request
    public Map<String, Object> createProductWithStock(Map<String, Object> request) {
        if (request.get("name") == null || request.get("price") == null || request.get("quantity") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, price and quantity are required");
        }

        Map<String, Object> productRequest = new LinkedHashMap<>();
        productRequest.put("name", request.get("name"));
        productRequest.put("category", request.get("category"));
        productRequest.put("price", request.get("price"));

        Map<String, Object> product;
        try {
            product = productClient.createProduct(productRequest);
        } catch (RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        InventoryItem item = new InventoryItem();
        item.setProductId(Long.valueOf(String.valueOf(product.get("id"))));
        item.setQuantity(Integer.valueOf(String.valueOf(request.get("quantity"))));
        item.setLocation(request.get("location") == null ? null : String.valueOf(request.get("location")));

        return toResponse(inventoryRepository.save(item), product);
    }

    // One inventory record + its product details (Feign GET by id)
    public Map<String, Object> getInventoryWithProduct(Long id) {
        InventoryItem item = findItem(id);
        return toResponse(item, fetchProduct(item.getProductId()));
    }

    // All inventory records with product details: ONE Feign call for all products, joined in memory
    public List<Map<String, Object>> getAllInventoryWithProducts() {
        List<InventoryItem> items = inventoryRepository.findAll();

        List<Map<String, Object>> products;
        try {
            products = productClient.getAllProducts();
        } catch (RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        Map<Long, Map<String, Object>> productMap = new HashMap<>();
        for (Map<String, Object> product : products) {
            productMap.put(Long.valueOf(String.valueOf(product.get("id"))), product);
        }

        return items.stream()
                .map(item -> toResponse(item, productMap.get(item.getProductId())))
                .toList();
    }

    // ======================= Helpers =======================

    private Map<String, Object> fetchProduct(Long productId) {
        try {
            return productClient.getProductById(productId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found with id " + productId);
        } catch (RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    private InventoryItem findItem(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Inventory not found with id " + id));
    }

    private Map<String, Object> toResponse(InventoryItem item, Map<String, Object> product) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("inventoryId", item.getId());
        response.put("productId", item.getProductId());
        response.put("productName", product == null ? null : product.get("name"));
        response.put("category", product == null ? null : product.get("category"));
        response.put("price", product == null ? null : product.get("price"));
        response.put("quantity", item.getQuantity());
        response.put("location", item.getLocation());
        return response;
    }
}
