package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.Reservation;
import com.example.inventoryservice.repository.InventoryItemRepository;
import com.example.inventoryservice.repository.ReservationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryItemRepository itemRepository;
    private final ReservationRepository reservationRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String inventoryResultTopic;

    public InventoryService(InventoryItemRepository itemRepository,
                            ReservationRepository reservationRepository,
                            KafkaTemplate<String, String> kafkaTemplate,
                            ObjectMapper objectMapper,
                            @Value("${app.topics.inventory-result}") String inventoryResultTopic) {
        this.itemRepository = itemRepository;
        this.reservationRepository = reservationRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.inventoryResultTopic = inventoryResultTopic;
    }

    // ======================= REST operations =======================

    public InventoryItem createItem(InventoryItem item) {
        if (item.getProductName() == null || item.getProductName().isBlank()
                || item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0
                || item.getAvailableQuantity() == null || item.getAvailableQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "productName, unitPrice (greater than 0) and availableQuantity (0 or more) are required");
        }
        item.setId(null);
        return itemRepository.save(item);
    }

    public List<InventoryItem> getAllItems() {
        return itemRepository.findAll();
    }

    public Optional<InventoryItem> getItemById(Long id) {
        return itemRepository.findById(id);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // ======================= CONSUMER + PRODUCER: handle ORDER_CREATED, publish the result =======================

    // One local database transaction. If anything fails (including publishing), the stock change is rolled back
    // and Kafka delivers the event again.
    @Transactional
    public void processOrder(Map<String, Object> orderEvent) {
        Long orderId = Long.valueOf(String.valueOf(orderEvent.get("orderId")));
        Long productId = Long.valueOf(String.valueOf(orderEvent.get("productId")));
        int quantity = Integer.parseInt(String.valueOf(orderEvent.get("quantity")));

        // Idempotent: Kafka can deliver an event more than once (at-least-once delivery)
        if (reservationRepository.existsByOrderId(orderId)) {
            log.info("Order {} was already processed, duplicate event ignored", orderId);
            return;
        }

        Map<String, Object> result = baseResult(orderEvent);

        Optional<InventoryItem> found = itemRepository.findByIdForUpdate(productId);
        if (found.isEmpty()) {
            reject(result, "Product not found with id " + productId);
        } else if (found.get().getAvailableQuantity() < quantity) {
            reject(result, "Insufficient stock for '" + found.get().getProductName()
                    + "'. Available: " + found.get().getAvailableQuantity());
        } else {
            InventoryItem item = found.get();
            item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
            itemRepository.save(item);

            Reservation reservation = new Reservation();
            reservation.setOrderId(orderId);
            reservation.setProductId(productId);
            reservation.setQuantity(quantity);
            reservation.setCreatedAt(LocalDateTime.now());
            reservationRepository.save(reservation);

            result.put("eventType", "STOCK_RESERVED");
            result.put("productName", item.getProductName());
            result.put("unitPrice", item.getUnitPrice());
            result.put("totalAmount", item.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        publish(orderId, result);
    }

    // ======================= Helpers =======================

    private Map<String, Object> baseResult(Map<String, Object> orderEvent) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("eventId", UUID.randomUUID().toString());
        result.put("eventType", "STOCK_RESERVED");
        result.put("orderId", orderEvent.get("orderId"));
        result.put("customerName", orderEvent.get("customerName"));
        result.put("customerEmail", orderEvent.get("customerEmail"));
        result.put("productId", orderEvent.get("productId"));
        result.put("quantity", orderEvent.get("quantity"));
        result.put("occurredAt", LocalDateTime.now().toString());
        return result;
    }

    private void reject(Map<String, Object> result, String reason) {
        result.put("eventType", "STOCK_REJECTED");
        result.put("reason", reason);
    }

    private void publish(Long orderId, Map<String, Object> result) {
        try {
            String payload = objectMapper.writeValueAsString(result);
            // wait (max 5 s) until Kafka confirms, so a failure rolls the transaction back
            kafkaTemplate.send(inventoryResultTopic, String.valueOf(orderId), payload).get(5, TimeUnit.SECONDS);
            log.info("Published {} for order {}", result.get("eventType"), orderId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing the result of order " + orderId, e);
        } catch (JsonProcessingException | java.util.concurrent.ExecutionException
                 | java.util.concurrent.TimeoutException e) {
            throw new IllegalStateException("Could not publish the result of order " + orderId, e);
        }
    }
}
