package com.example.ordertesting.service;

import com.example.ordertesting.entity.CustomerOrder;
import com.example.ordertesting.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public CustomerOrder createOrder(CustomerOrder order) {
        order.setId(null);
        order.setStatus("CREATED");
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

    public List<CustomerOrder> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    public CustomerOrder updateStatus(Long id, String status) {
        CustomerOrder order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.delete(getOrderById(id));
    }
}
