package com.example.order.service;

import com.example.order.entity.Order;
import com.example.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;

    // This RestTemplate speaks mutual TLS: it presents order-service's certificate
    // and only trusts servers certified by the internal CA.
    private final RestTemplate mtlsRestTemplate;

    @Value("${inventory.service.url}")
    private String inventoryUrl;

    @Value("${payment.service.url}")
    private String paymentUrl;

    public OrderService(OrderRepository orderRepository, RestTemplateBuilder builder, SslBundles sslBundles) {
        this.orderRepository = orderRepository;
        this.mtlsRestTemplate = builder.setSslBundle(sslBundles.getBundle("internal")).build();
    }

    public Order createOrder(Order request) {
        if (request.getSku() == null || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sku and a positive quantity are required");
        }

        // 1. Ask inventory-service for the product (mTLS call)
        Map<?, ?> item;
        try {
            item = mtlsRestTemplate.getForObject(inventoryUrl + "/internal/inventory/" + request.getSku(), Map.class);
        } catch (RestClientException e) {
            throw translate(e, "inventory-service");
        }
        double price = ((Number) item.get("price")).doubleValue();

        // 2. Reserve the stock (mTLS call)
        try {
            mtlsRestTemplate.postForObject(inventoryUrl + "/internal/inventory/" + request.getSku() + "/reserve",
                    Map.of("quantity", request.getQuantity()), Map.class);
        } catch (RestClientException e) {
            throw translate(e, "inventory-service");
        }

        Order order = new Order();
        order.setSku(request.getSku());
        order.setQuantity(request.getQuantity());
        order.setAmount(price * request.getQuantity());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        // 3. Take the payment (mTLS call)
        try {
            Map<?, ?> payment = mtlsRestTemplate.postForObject(paymentUrl + "/internal/payments",
                    Map.of("orderId", order.getId(), "amount", order.getAmount()), Map.class);
            order.setPaymentId(((Number) payment.get("id")).longValue());
            order.setStatus("CONFIRMED");
        } catch (RestClientException e) {
            order.setStatus("PAYMENT_FAILED");
            orderRepository.save(order);
            throw translate(e, "payment-service");
        }

        log.info("Order {} confirmed with payment {}", order.getId(), order.getPaymentId());
        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Turns a failed internal call into a clear HTTP error for the outside caller
    private ResponseStatusException translate(RestClientException e, String service) {
        if (e instanceof HttpClientErrorException.NotFound) {
            return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in " + service);
        }
        if (e instanceof HttpClientErrorException.Conflict) {
            return new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
        }
        if (e instanceof HttpClientErrorException.Forbidden) {
            return new ResponseStatusException(HttpStatus.BAD_GATEWAY, service + " refused this service's identity (403)");
        }
        log.error("Call to {} failed: {}", service, e.getMessage());
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Cannot reach " + service + " over mTLS: " + e.getMessage());
    }
}
