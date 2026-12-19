package com.example.outbox.service;

import com.example.outbox.entity.Order;
import com.example.outbox.entity.OutboxEvent;
import com.example.outbox.repository.OrderRepository;
import com.example.outbox.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
    }

    // The order row and its outbox row are saved in ONE database transaction.
    // Either both are saved or neither is, so an event is never lost.
    @Transactional
    public Order createOrder(String idempotencyKey, Order request) {

        // Idempotency check: same key => return the order created earlier
        Optional<Order> existing = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate request for key '{}' -> returning existing order {}", idempotencyKey, existing.get().getId());
            Order order = existing.get();
            order.setReplayed(true);
            return order;
        }

        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setProduct(request.getProduct());
        order.setAmount(request.getAmount());
        order.setStatus("CREATED");
        order.setIdempotencyKey(idempotencyKey);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        String payload = "{\"orderId\":" + order.getId()
                + ",\"customerName\":\"" + order.getCustomerName() + "\""
                + ",\"product\":\"" + order.getProduct() + "\""
                + ",\"amount\":" + order.getAmount() + "}";
        outboxEventRepository.save(new OutboxEvent("ORDER", order.getId(), "OrderCreated", payload));

        log.info("Order {} saved together with its OrderCreated outbox event", order.getId());
        return order;
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }
}
