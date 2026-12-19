package com.example.ecommerce.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.ecommerce.order.entity.CustomerOrder;
import com.example.ecommerce.order.repository.CustomerOrderRepository;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${services.product-url}")
    private String productUrl;

    @Value("${services.payment-url}")
    private String paymentUrl;

    public OrderService(CustomerOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public CustomerOrder placeOrder(CustomerOrder request, Jwt jwt) {
        // Token propagation: the same JWT is forwarded to the other microservices
        String token = jwt.getTokenValue();

        Map<?, ?> product;
        try {
            product = restClient.get()
                    .uri(productUrl + "/api/products/{id}", request.getProductId())
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Product not available: " + request.getProductId());
        }
        if (product == null || product.get("price") == null) {
            throw new IllegalArgumentException("Product not available: " + request.getProductId());
        }

        BigDecimal price = new BigDecimal(String.valueOf(product.get("price")));
        CustomerOrder order = new CustomerOrder();
        order.setCustomerId(request.getCustomerId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(price.multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setOrderedBy(jwt.getClaimAsString("preferred_username"));
        order.setOrderedAt(LocalDateTime.now());
        order.setStatus("PLACED");
        order = orderRepository.save(order);

        try {
            restClient.post()
                    .uri(paymentUrl + "/api/payments")
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("orderId", order.getId(), "amount", order.getTotalAmount(), "method", "CARD"))
                    .retrieve()
                    .toBodilessEntity();
            order.setStatus("PAID");
        } catch (RestClientException ex) {
            order.setStatus("PAYMENT_FAILED");
        }
        return orderRepository.save(order);
    }

    public List<CustomerOrder> findOrders(String username, boolean admin) {
        return admin ? orderRepository.findAll() : orderRepository.findByOrderedBy(username);
    }
}
