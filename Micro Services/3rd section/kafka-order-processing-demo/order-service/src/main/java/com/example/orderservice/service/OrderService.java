package com.example.orderservice.service;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.repository.CustomerOrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CustomerOrderRepository orderRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String orderCreatedTopic;

    public OrderService(CustomerOrderRepository orderRepository,
                        KafkaTemplate<String, String> kafkaTemplate,
                        ObjectMapper objectMapper,
                        @Value("${app.topics.order-created}") String orderCreatedTopic) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.orderCreatedTopic = orderCreatedTopic;
    }

    // ======================= Read operations =======================

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<CustomerOrder> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    // ======================= PRODUCER: create the order and publish ORDER_CREATED =======================

    public CustomerOrder createOrder(CustomerOrder request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()
                || request.getCustomerEmail() == null || request.getCustomerEmail().isBlank()
                || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerName, customerEmail, productId and a positive quantity are required");
        }

        // 1. Save the order in our own database. It stays PENDING until the stock check result arrives.
        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        // 2. Publish the event. Nobody is called directly: inventory and notification react to the event.
        Long orderId = order.getId();
        String payload = toJson(buildOrderCreatedEvent(order));
        try {
            // key = orderId, so all events of one order go to the same partition (kept in order)
            kafkaTemplate.send(orderCreatedTopic, String.valueOf(orderId), payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Could not publish ORDER_CREATED for order {}", orderId, ex);
                            markPublishFailed(orderId, ex.getMessage());
                        } else {
                            log.info("Published ORDER_CREATED for order {} (partition {}, offset {})", orderId,
                                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                        }
                    });
        } catch (RuntimeException e) {
            log.error("Kafka is not reachable, order {} was not published", orderId, e);
            markPublishFailed(orderId, "Kafka is not reachable");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Event broker is unavailable. Order " + orderId + " was saved with status EVENT_PUBLISH_FAILED");
        }
        return order;
    }

    // ======================= CONSUMER side: apply the result of the stock check =======================

    public void handleInventoryResult(Map<String, Object> event) {
        Long orderId = Long.valueOf(String.valueOf(event.get("orderId")));
        String eventType = String.valueOf(event.get("eventType"));

        Optional<CustomerOrder> found = orderRepository.findById(orderId);
        if (found.isEmpty()) {
            log.warn("Result received for unknown order {}, ignored", orderId);
            return;
        }

        CustomerOrder order = found.get();
        // Idempotent: a duplicate event must not change an order that is already decided
        if (!"PENDING".equals(order.getStatus())) {
            log.info("Order {} is already {}, duplicate {} ignored", orderId, order.getStatus(), eventType);
            return;
        }

        if ("STOCK_RESERVED".equals(eventType)) {
            order.setProductName(String.valueOf(event.get("productName")));
            order.setUnitPrice(new BigDecimal(String.valueOf(event.get("unitPrice"))));
            order.setTotalAmount(new BigDecimal(String.valueOf(event.get("totalAmount"))));
            order.setStatus("CONFIRMED");
        } else {
            order.setStatus("REJECTED");
            order.setFailureReason(String.valueOf(event.get("reason")));
        }
        orderRepository.save(order);
        log.info("Order {} is now {}", orderId, order.getStatus());
    }

    // ======================= Helpers =======================

    private Map<String, Object> buildOrderCreatedEvent(CustomerOrder order) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", "ORDER_CREATED");
        event.put("orderId", order.getId());
        event.put("customerName", order.getCustomerName());
        event.put("customerEmail", order.getCustomerEmail());
        event.put("productId", order.getProductId());
        event.put("quantity", order.getQuantity());
        event.put("occurredAt", LocalDateTime.now().toString());
        return event;
    }

    private void markPublishFailed(Long orderId, String reason) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus("EVENT_PUBLISH_FAILED");
            order.setFailureReason(reason);
            orderRepository.save(order);
        });
    }

    private String toJson(Map<String, Object> event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert the event to JSON", e);
        }
    }
}
