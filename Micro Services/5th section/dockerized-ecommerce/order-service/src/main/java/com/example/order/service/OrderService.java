package com.example.order.service;

import com.example.order.entity.CustomerOrder;
import com.example.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final String productServiceUrl;

    // Inside Docker the URL is http://product-service:8081 (the Compose service name)
    public OrderService(OrderRepository orderRepository,
                        @Value("${product.service.url}") String productServiceUrl) {
        this.orderRepository = orderRepository;
        this.productServiceUrl = productServiceUrl;
    }

    @SuppressWarnings("unchecked")
    public CustomerOrder placeOrder(CustomerOrder request) {
        Map<String, Object> product;
        try {
            product = restTemplate.getForObject(
                    productServiceUrl + "/api/products/" + request.getProductId(), Map.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Product not found with id " + request.getProductId());
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "product-service is not reachable");
        }

        int stock = ((Number) product.get("stock")).intValue();
        double price = ((Number) product.get("price")).doubleValue();
        if (request.getQuantity() == null || request.getQuantity() <= 0 || request.getQuantity() > stock) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid quantity. Available stock: " + stock);
        }

        CustomerOrder order = new CustomerOrder();
        order.setProductId(request.getProductId());
        order.setProductName((String) product.get("name"));
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(price * request.getQuantity());
        order.setStatus("PLACED");
        return orderRepository.save(order);
    }

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public CustomerOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found with id " + id));
    }
}
