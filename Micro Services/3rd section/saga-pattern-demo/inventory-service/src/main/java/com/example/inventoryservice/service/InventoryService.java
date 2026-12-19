package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.Reservation;
import com.example.inventoryservice.repository.InventoryItemRepository;
import com.example.inventoryservice.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class InventoryService {

    private final InventoryItemRepository itemRepository;
    private final ReservationRepository reservationRepository;

    // Test switch: when true, the release (compensation) call fails, so we can see COMPENSATION_PENDING
    private final AtomicBoolean releaseFails = new AtomicBoolean(false);

    public InventoryService(InventoryItemRepository itemRepository, ReservationRepository reservationRepository) {
        this.itemRepository = itemRepository;
        this.reservationRepository = reservationRepository;
    }

    // ======================= Inventory items =======================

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

    // ======================= Saga step: reserve stock (local transaction) =======================

    @Transactional
    public Map<String, Object> reserve(Reservation request) {
        if (request.getOrderId() == null || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "orderId, productId and a positive quantity are required");
        }

        // Idempotent: the same order can be reserved only once
        Optional<Reservation> existing = reservationRepository.findByOrderId(request.getOrderId());
        if (existing.isPresent()) {
            if ("RESERVED".equals(existing.get().getStatus())) {
                return toResponse(existing.get(), findItem(existing.get().getProductId()));
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Reservation for order " + request.getOrderId() + " was already released");
        }

        InventoryItem item = findItem(request.getProductId());
        if (item.getAvailableQuantity() < request.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock for '" + item.getProductName() + "'. Available: "
                            + item.getAvailableQuantity());
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - request.getQuantity());
        itemRepository.save(item);

        Reservation reservation = new Reservation();
        reservation.setOrderId(request.getOrderId());
        reservation.setProductId(request.getProductId());
        reservation.setQuantity(request.getQuantity());
        reservation.setStatus("RESERVED");
        reservation.setCreatedAt(LocalDateTime.now());

        return toResponse(reservationRepository.save(reservation), item);
    }

    // ======================= Compensating transaction: release stock =======================

    @Transactional
    public Reservation release(Long orderId) {
        if (releaseFails.get()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Inventory release is temporarily unavailable (simulated failure)");
        }

        Reservation reservation = reservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No reservation found for order " + orderId));

        // Idempotent: releasing twice does not add the stock twice
        if (!"RELEASED".equals(reservation.getStatus())) {
            InventoryItem item = findItem(reservation.getProductId());
            item.setAvailableQuantity(item.getAvailableQuantity() + reservation.getQuantity());
            itemRepository.save(item);

            reservation.setStatus("RELEASED");
            reservationRepository.save(reservation);
        }
        return reservation;
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Optional<Reservation> getReservationByOrderId(Long orderId) {
        return reservationRepository.findByOrderId(orderId);
    }

    public void setReleaseFails(boolean value) {
        releaseFails.set(value);
    }

    public boolean isReleaseFails() {
        return releaseFails.get();
    }

    // ======================= Helpers =======================

    private InventoryItem findItem(Long productId) {
        return itemRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found with id " + productId));
    }

    private Map<String, Object> toResponse(Reservation reservation, InventoryItem item) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", reservation.getOrderId());
        response.put("productId", reservation.getProductId());
        response.put("productName", item.getProductName());
        response.put("unitPrice", item.getUnitPrice());
        response.put("quantity", reservation.getQuantity());
        response.put("totalAmount", item.getUnitPrice().multiply(BigDecimal.valueOf(reservation.getQuantity())));
        response.put("status", reservation.getStatus());
        return response;
    }
}
