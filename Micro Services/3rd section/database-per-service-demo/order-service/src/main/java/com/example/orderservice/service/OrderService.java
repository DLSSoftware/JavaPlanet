package com.example.orderservice.service;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.repository.CustomerOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CustomerOrderRepository orderRepository;
    private final RestClient productClient;

    public OrderService(CustomerOrderRepository orderRepository,
                        @Value("${product.service.url}") String productServiceUrl) {
        this.orderRepository = orderRepository;
        this.productClient = RestClient.builder().baseUrl(productServiceUrl).build();
    }

    // ======================= Local operations (order database only) =======================

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<CustomerOrder> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<CustomerOrder> getOrdersByCustomer(String customerName) {
        return orderRepository.findByCustomerName(customerName);
    }

    // ======================= Operations that need product data =======================

    public CustomerOrder placeOrder(CustomerOrder request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()
                || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerName, productId and a positive quantity are required");
        }

        // 1. Ask the product service (it owns product data) for the name and the current price
        Map<String, Object> product = fetchProduct(request.getProductId());

        // 2. Ask the product service to reduce ITS stock
        reduceStock(request.getProductId(), request.getQuantity());

        // 3. Save the order in OUR own database
        try {
            BigDecimal unitPrice = new BigDecimal(String.valueOf(product.get("price")));

            CustomerOrder order = new CustomerOrder();
            order.setCustomerName(request.getCustomerName());
            order.setProductId(request.getProductId());
            order.setProductName(String.valueOf(product.get("name")));
            order.setUnitPrice(unitPrice);
            order.setQuantity(request.getQuantity());
            order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(request.getQuantity())));
            order.setStatus("PLACED");
            order.setOrderDate(LocalDateTime.now());

            return orderRepository.save(order);
        } catch (RuntimeException e) {
            // There is no shared transaction between two databases, so we undo step 2 ourselves
            // (a compensating action, the idea behind the Saga pattern).
            log.error("Order could not be saved, restoring stock for product {}", request.getProductId(), e);
            restoreStockQuietly(request.getProductId(), request.getQuantity());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Order could not be saved. The reserved stock was restored.");
        }
    }

    // Order data (from the order database) + CURRENT product data (from the product service)
    public Map<String, Object> getOrderDetails(Long id) {
        CustomerOrder order = findOrder(id);
        Map<String, Object> product = fetchProduct(order.getProductId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", order.getId());
        response.put("customerName", order.getCustomerName());
        response.put("status", order.getStatus());
        response.put("quantity", order.getQuantity());
        response.put("priceAtOrderTime", order.getUnitPrice());
        response.put("totalAmount", order.getTotalAmount());
        response.put("productId", order.getProductId());
        response.put("currentProductName", product.get("name"));
        response.put("currentPrice", product.get("price"));
        response.put("currentStock", product.get("stock"));
        return response;
    }

    public CustomerOrder cancelOrder(Long id) {
        CustomerOrder order = findOrder(id);
        if ("CANCELLED".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order " + id + " is already cancelled");
        }

        // give the stock back through the product service; if it is down, the order stays unchanged
        try {
            productClient.post()
                    .uri("/api/products/{id}/restore-stock?quantity={q}", order.getProductId(), order.getQuantity())
                    .retrieve()
                    .toBodilessEntity();
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Product service is unavailable. The order was not cancelled.");
        }

        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }

    // ======================= Calls to product-service =======================

    private Map<String, Object> fetchProduct(Long productId) {
        try {
            return productClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found with id " + productId);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    private void reduceStock(Long productId, int quantity) {
        try {
            productClient.post()
                    .uri("/api/products/{id}/reduce-stock?quantity={q}", productId, quantity)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock for product id " + productId);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
    }

    private void restoreStockQuietly(Long productId, int quantity) {
        try {
            productClient.post()
                    .uri("/api/products/{id}/restore-stock?quantity={q}", productId, quantity)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException e) {
            log.error("Could not restore stock for product {}. Manual correction needed.", productId, e);
        }
    }

    private CustomerOrder findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order not found with id " + id));
    }
}
