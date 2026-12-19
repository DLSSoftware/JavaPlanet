package com.example.aievaluation.service;

import com.example.aievaluation.entity.CustomerOrder;
import com.example.aievaluation.repository.OrderRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<CustomerOrder> findAll() {
        return orderRepository.findAll();
    }

    public CustomerOrder create(CustomerOrder order) {
        if (order.getOrderId() == null || order.getOrderId().isBlank()
                || order.getStatus() == null || order.getStatus().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId and status are required");
        }
        if (orderRepository.existsByOrderId(order.getOrderId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already exists: " + order.getOrderId());
        }
        order.setId(null);
        order.setStatus(order.getStatus().trim().toUpperCase());
        return orderRepository.save(order);
    }
}
