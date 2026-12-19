package com.example.orderservice.service;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.repository.CustomerOrderRepository;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final RestClient customerClient;
    private final RestClient productClient;

    public OrderService(CustomerOrderRepository orderRepository,
                        @Value("${customer.service.url}") String customerServiceUrl,
                        @Value("${product.service.url}") String productServiceUrl) {
        this.orderRepository = orderRepository;
        this.customerClient = RestClient.builder().baseUrl(customerServiceUrl).build();
        this.productClient = RestClient.builder().baseUrl(productServiceUrl).build();
    }

    public CustomerOrder placeOrder(CustomerOrder request) {
        if (request.getCustomerId() == null || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerId, productId and a positive quantity are required");
        }

        // 1. Ask the Customer context: does this customer exist?
        try {
            customerClient.get()
                    .uri("/api/customers/{id}", request.getCustomerId())
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Customer not found with id " + request.getCustomerId());
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Customer service is unavailable");
        }

        // 2. Ask the Product context: name and current price
        Map<String, Object> product;
        try {
            product = productClient.get()
                    .uri("/api/products/{id}", request.getProductId())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Product not found with id " + request.getProductId());
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        // 3. Ask the Product context to reduce stock (it owns the stock data)
        try {
            productClient.post()
                    .uri("/api/products/{id}/reduce-stock?quantity={q}", request.getProductId(), request.getQuantity())
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock for product id " + request.getProductId());
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        // 4. Save the order in the Order context's own database
        BigDecimal unitPrice = new BigDecimal(String.valueOf(product.get("price")));

        CustomerOrder order = new CustomerOrder();
        order.setCustomerId(request.getCustomerId());
        order.setProductId(request.getProductId());
        order.setProductName(String.valueOf(product.get("name")));
        order.setUnitPrice(unitPrice);
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<CustomerOrder> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<CustomerOrder> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}
