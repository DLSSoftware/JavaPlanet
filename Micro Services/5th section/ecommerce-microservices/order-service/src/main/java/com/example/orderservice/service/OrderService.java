package com.example.orderservice.service;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final RestClient rest = RestClient.create();

    @Value("${services.user-url}")
    private String userUrl;
    @Value("${services.product-url}")
    private String productUrl;
    @Value("${services.inventory-url}")
    private String inventoryUrl;
    @Value("${services.payment-url}")
    private String paymentUrl;

    public CustomerOrder placeOrder(CustomerOrder request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain at least one item");
        }
        List<OrderItem> reserved = new ArrayList<>();
        try {
            // 1. User Service: the customer must exist
            rest.get().uri(userUrl + "/api/users/{id}", request.getUserId()).retrieve().toBodilessEntity();

            // 2. Product Service: read the current price of each product
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : request.getItems()) {
                Map<?, ?> product = rest.get().uri(productUrl + "/api/products/{id}", item.getProductId())
                        .retrieve().body(Map.class);
                item.setProductName(String.valueOf(product.get("name")));
                item.setPrice(new BigDecimal(String.valueOf(product.get("price"))));
                total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            // 3. Inventory Service: reserve the stock
            for (OrderItem item : request.getItems()) {
                rest.put().uri(inventoryUrl + "/api/inventory/{id}/reserve?quantity={q}",
                        item.getProductId(), item.getQuantity()).retrieve().toBodilessEntity();
                reserved.add(item);
            }

            // 4. Payment Service: charge the customer
            Map<?, ?> payment = rest.post().uri(paymentUrl + "/api/payments")
                    .body(Map.of("userId", request.getUserId(), "amount", total, "method", request.getPaymentMethod()))
                    .retrieve().body(Map.class);

            request.setId(null);
            request.setTotalAmount(total);
            request.setPaymentId(Long.valueOf(String.valueOf(payment.get("id"))));
            request.setCreatedAt(LocalDateTime.now());

            if ("SUCCESS".equals(payment.get("status"))) {
                request.setStatus("CONFIRMED");
            } else {
                releaseStock(reserved);          // compensate: give the stock back
                request.setStatus("PAYMENT_FAILED");
            }
            return repository.save(request);

        } catch (RestClientResponseException e) {
            releaseStock(reserved);              // compensate on any downstream failure
            throw new ResponseStatusException(e.getStatusCode(), "Order failed: " + e.getResponseBodyAsString());
        }
    }

    public CustomerOrder getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }

    public List<CustomerOrder> getByUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<CustomerOrder> getAll() {
        return repository.findAll();
    }

    private void releaseStock(List<OrderItem> reserved) {
        for (OrderItem item : reserved) {
            rest.put().uri(inventoryUrl + "/api/inventory/{id}/release?quantity={q}",
                    item.getProductId(), item.getQuantity()).retrieve().toBodilessEntity();
        }
    }
}
