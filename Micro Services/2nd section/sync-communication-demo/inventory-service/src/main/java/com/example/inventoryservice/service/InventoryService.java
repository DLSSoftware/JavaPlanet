package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<Map<String, Object>>() {
            };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_TYPE =
            new ParameterizedTypeReference<List<Map<String, Object>>>() {
            };

    private final InventoryRepository inventoryRepository;
    private final ProductClient productClient;        // 3. OpenFeign (declarative)
    private final RestClient productRestClient;       // 1. RestClient (fluent, synchronous)
    private final WebClient productWebClient;         // 2. WebClient (reactive, used in blocking mode)

    public InventoryService(InventoryRepository inventoryRepository,
                            ProductClient productClient,
                            @Value("${product.service.url}") String productServiceUrl) {
        this.inventoryRepository = inventoryRepository;
        this.productClient = productClient;
        this.productRestClient = RestClient.builder().baseUrl(productServiceUrl).build();
        this.productWebClient = WebClient.builder().baseUrl(productServiceUrl).build();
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

    // ======================= Operations that call product-service =======================

    // Create inventory for an EXISTING product (product is validated with the chosen client)
    public InventoryItem createInventory(InventoryItem request, String client) {
        if (request.getProductId() == null || request.getQuantity() == null || request.getQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "productId and a non-negative quantity are required");
        }

        fetchProduct(request.getProductId(), client);

        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Inventory already exists for product id " + request.getProductId());
        }

        request.setId(null);
        return inventoryRepository.save(request);
    }

    // Create a NEW product (POST through the chosen client) and its inventory record
    public Map<String, Object> createProductWithStock(Map<String, Object> request, String client) {
        if (request.get("name") == null || request.get("price") == null || request.get("quantity") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, price and quantity are required");
        }

        Map<String, Object> productRequest = new LinkedHashMap<>();
        productRequest.put("name", request.get("name"));
        productRequest.put("category", request.get("category"));
        productRequest.put("price", request.get("price"));

        Map<String, Object> product = createProduct(productRequest, client);

        InventoryItem item = new InventoryItem();
        item.setProductId(Long.valueOf(String.valueOf(product.get("id"))));
        item.setQuantity(Integer.valueOf(String.valueOf(request.get("quantity"))));
        item.setLocation(request.get("location") == null ? null : String.valueOf(request.get("location")));

        return toResponse(inventoryRepository.save(item), product, client);
    }

    // One inventory record + product details
    public Map<String, Object> getInventoryWithProduct(Long id, String client) {
        InventoryItem item = findItem(id);
        return toResponse(item, fetchProduct(item.getProductId(), client), client);
    }

    // All inventory records + product details (ONE call for all products, joined in memory)
    public List<Map<String, Object>> getAllInventoryWithProducts(String client) {
        List<InventoryItem> items = inventoryRepository.findAll();
        List<Map<String, Object>> products = fetchAllProducts(client);

        Map<Long, Map<String, Object>> productMap = new HashMap<>();
        for (Map<String, Object> product : products) {
            productMap.put(Long.valueOf(String.valueOf(product.get("id"))), product);
        }

        return items.stream()
                .map(item -> toResponse(item, productMap.get(item.getProductId()), client))
                .toList();
    }

    // Call the same endpoint with all three clients and measure the time of each
    public Map<String, Object> compareClients(Long id) {
        InventoryItem item = findItem(id);

        Map<String, Object> result = new LinkedHashMap<>();
        for (String client : List.of("restclient", "webclient", "feign")) {
            long start = System.nanoTime();
            Map<String, Object> product = fetchProduct(item.getProductId(), client);
            long millis = (System.nanoTime() - start) / 1_000_000;

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("productName", product.get("name"));
            entry.put("timeMs", millis);
            result.put(client, entry);
        }
        return result;
    }

    // ======================= The three clients =======================

    private Map<String, Object> fetchProduct(Long productId, String client) {
        try {
            return switch (normalize(client)) {
                case "restclient" -> productRestClient.get()
                        .uri("/api/products/{id}", productId)
                        .retrieve()
                        .body(MAP_TYPE);
                case "webclient" -> productWebClient.get()
                        .uri("/api/products/{id}", productId)
                        .retrieve()
                        .bodyToMono(MAP_TYPE)
                        .block();                      // block() makes the reactive call synchronous
                case "feign" -> productClient.getProductById(productId);
                default -> throw unsupportedClient(client);
            };
        } catch (HttpClientErrorException.NotFound | WebClientResponseException.NotFound
                 | FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found with id " + productId);
        } catch (ResourceAccessException | WebClientRequestException | RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    private List<Map<String, Object>> fetchAllProducts(String client) {
        try {
            return switch (normalize(client)) {
                case "restclient" -> productRestClient.get()
                        .uri("/api/products")
                        .retrieve()
                        .body(LIST_TYPE);
                case "webclient" -> productWebClient.get()
                        .uri("/api/products")
                        .retrieve()
                        .bodyToMono(LIST_TYPE)
                        .block();
                case "feign" -> productClient.getAllProducts();
                default -> throw unsupportedClient(client);
            };
        } catch (ResourceAccessException | WebClientRequestException | RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    private Map<String, Object> createProduct(Map<String, Object> productRequest, String client) {
        try {
            return switch (normalize(client)) {
                case "restclient" -> productRestClient.post()
                        .uri("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(productRequest)
                        .retrieve()
                        .body(MAP_TYPE);
                case "webclient" -> productWebClient.post()
                        .uri("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(productRequest)
                        .retrieve()
                        .bodyToMono(MAP_TYPE)
                        .block();
                case "feign" -> productClient.createProduct(productRequest);
                default -> throw unsupportedClient(client);
            };
        } catch (ResourceAccessException | WebClientRequestException | RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    // ======================= Helpers =======================

    private String normalize(String client) {
        return client == null ? "feign" : client.trim().toLowerCase();
    }

    private ResponseStatusException unsupportedClient(String client) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Unsupported client '" + client + "'. Use restclient, webclient or feign");
    }

    private InventoryItem findItem(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Inventory not found with id " + id));
    }

    private Map<String, Object> toResponse(InventoryItem item, Map<String, Object> product, String client) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("inventoryId", item.getId());
        response.put("productId", item.getProductId());
        response.put("productName", product == null ? null : product.get("name"));
        response.put("category", product == null ? null : product.get("category"));
        response.put("price", product == null ? null : product.get("price"));
        response.put("quantity", item.getQuantity());
        response.put("location", item.getLocation());
        response.put("fetchedUsing", normalize(client));
        return response;
    }
}
