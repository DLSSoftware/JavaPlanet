package com.example.orderservice.service;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.entity.SagaLog;
import com.example.orderservice.repository.CustomerOrderRepository;
import com.example.orderservice.repository.SagaLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// The ORCHESTRATOR of the saga. It runs the steps in order and, when a step fails,
// runs the compensating transactions of the steps that already succeeded.
//
//   T1 create order (PENDING)   -> C1 mark the order REJECTED / CANCELLED
//   T2 reserve stock            -> C2 release stock
//   T3 take payment             -> C3 refund payment
@Service
public class OrderService {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<Map<String, Object>>() {
            };

    private final CustomerOrderRepository orderRepository;
    private final SagaLogRepository sagaLogRepository;
    private final RestClient inventoryClient;
    private final RestClient paymentClient;

    public OrderService(CustomerOrderRepository orderRepository,
                        SagaLogRepository sagaLogRepository,
                        @Value("${inventory.service.url}") String inventoryUrl,
                        @Value("${payment.service.url}") String paymentUrl) {
        this.orderRepository = orderRepository;
        this.sagaLogRepository = sagaLogRepository;
        this.inventoryClient = buildClient(inventoryUrl);
        this.paymentClient = buildClient(paymentUrl);
    }

    // ======================= Read operations =======================

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<CustomerOrder> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<SagaLog> getSagaLog(Long orderId) {
        findOrder(orderId);
        return sagaLogRepository.findByOrderIdOrderByIdAsc(orderId);
    }

    // ======================= THE SAGA: place an order =======================

    public CustomerOrder placeOrder(CustomerOrder request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()
                || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerName, productId and a positive quantity are required");
        }

        // ---- T1: create the order in our own database (local transaction) ----
        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(request.getCustomerName());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);
        logStep(order.getId(), "CREATE_ORDER", "SUCCESS", "Order created with status PENDING");

        // ---- T2: reserve stock in inventory-service ----
        Map<String, Object> reservation;
        try {
            reservation = reserveInventory(order);
        } catch (SagaStepException e) {
            logStep(order.getId(), "RESERVE_INVENTORY", "FAILED", e.getMessage());
            // nothing else succeeded yet, so there is nothing to compensate
            return finish(order, "REJECTED", e.getMessage());
        }

        BigDecimal unitPrice = new BigDecimal(String.valueOf(reservation.get("unitPrice")));
        order.setProductName(String.valueOf(reservation.get("productName")));
        order.setUnitPrice(unitPrice);
        order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(order.getQuantity())));
        orderRepository.save(order);
        logStep(order.getId(), "RESERVE_INVENTORY", "SUCCESS",
                "Reserved " + order.getQuantity() + " unit(s) of " + order.getProductName());

        // ---- T3: take the payment in payment-service ----
        try {
            Map<String, Object> payment = processPayment(order);
            if (!"SUCCESS".equals(String.valueOf(payment.get("status")))) {
                throw new SagaStepException("Payment declined: " + payment.get("reason"));
            }
            logStep(order.getId(), "PROCESS_PAYMENT", "SUCCESS",
                    "Payment approved, transaction " + payment.get("transactionId"));
        } catch (SagaStepException e) {
            logStep(order.getId(), "PROCESS_PAYMENT", "FAILED", e.getMessage());
            // ---- compensate: undo the steps that already succeeded ----
            boolean compensated = compensate(order);
            return finish(order, compensated ? "CANCELLED" : "COMPENSATION_PENDING", e.getMessage());
        }

        // ---- all steps succeeded ----
        return finish(order, "CONFIRMED", null);
    }

    // ======================= Cancel a confirmed order (compensation chain) =======================

    public CustomerOrder cancelOrder(Long id) {
        CustomerOrder order = findOrder(id);
        if (!"CONFIRMED".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only CONFIRMED orders can be cancelled. Current status: " + order.getStatus());
        }
        boolean compensated = compensate(order);
        return finish(order, compensated ? "CANCELLED" : "COMPENSATION_PENDING",
                compensated ? "Cancelled by the customer"
                        : "Cancelled by the customer, but the compensation is not finished");
    }

    // ======================= Retry a compensation that failed =======================

    public CustomerOrder retryCompensation(Long id) {
        CustomerOrder order = findOrder(id);
        if (!"COMPENSATION_PENDING".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only COMPENSATION_PENDING orders can be retried. Current status: " + order.getStatus());
        }
        boolean compensated = compensate(order);
        return finish(order, compensated ? "CANCELLED" : "COMPENSATION_PENDING", order.getFailureReason());
    }

    // ======================= Compensating transactions =======================

    // Undo in REVERSE order of the steps: first the payment, then the stock.
    // Both calls are idempotent, so running them again is safe.
    private boolean compensate(CustomerOrder order) {
        boolean paymentOk = refundPayment(order);
        boolean inventoryOk = releaseInventory(order);
        return paymentOk && inventoryOk;
    }

    private boolean refundPayment(CustomerOrder order) {
        try {
            paymentClient.post()
                    .uri("/api/payments/order/{orderId}/refund", order.getId())
                    .retrieve()
                    .toBodilessEntity();
            logStep(order.getId(), "COMPENSATE_PAYMENT", "SUCCESS", "Payment refunded (or nothing to refund)");
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            logStep(order.getId(), "COMPENSATE_PAYMENT", "SUCCESS", "No payment found, nothing to refund");
            return true;
        } catch (RestClientException e) {
            logStep(order.getId(), "COMPENSATE_PAYMENT", "FAILED", "Could not refund: " + e.getMessage());
            return false;
        }
    }

    private boolean releaseInventory(CustomerOrder order) {
        try {
            inventoryClient.post()
                    .uri("/api/inventory/reservations/{orderId}/release", order.getId())
                    .retrieve()
                    .toBodilessEntity();
            logStep(order.getId(), "COMPENSATE_INVENTORY", "SUCCESS", "Reserved stock released");
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            logStep(order.getId(), "COMPENSATE_INVENTORY", "SUCCESS", "No reservation found, nothing to release");
            return true;
        } catch (RestClientException e) {
            logStep(order.getId(), "COMPENSATE_INVENTORY", "FAILED", "Could not release stock: " + e.getMessage());
            return false;
        }
    }

    // ======================= Calls to the other services =======================

    private Map<String, Object> reserveInventory(CustomerOrder order) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderId", order.getId());
        body.put("productId", order.getProductId());
        body.put("quantity", order.getQuantity());

        try {
            return inventoryClient.post()
                    .uri("/api/inventory/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(MAP_TYPE);
        } catch (RestClientResponseException e) {
            throw new SagaStepException("Inventory service: " + errorMessage(e));
        } catch (ResourceAccessException e) {
            throw new SagaStepException("Inventory service is unavailable");
        }
    }

    private Map<String, Object> processPayment(CustomerOrder order) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderId", order.getId());
        body.put("customerName", order.getCustomerName());
        body.put("amount", order.getTotalAmount());

        try {
            return paymentClient.post()
                    .uri("/api/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(MAP_TYPE);
        } catch (RestClientResponseException e) {
            throw new SagaStepException("Payment service: " + errorMessage(e));
        } catch (ResourceAccessException e) {
            throw new SagaStepException("Payment service is unavailable");
        }
    }

    // ======================= Helpers =======================

    private CustomerOrder finish(CustomerOrder order, String status, String reason) {
        order.setStatus(status);
        order.setFailureReason(reason);
        CustomerOrder saved = orderRepository.save(order);
        logStep(saved.getId(), "SAGA_RESULT", status, reason == null ? "Order completed successfully" : reason);
        return saved;
    }

    private void logStep(Long orderId, String step, String status, String message) {
        sagaLogRepository.save(new SagaLog(orderId, step, status, message));
    }

    private CustomerOrder findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order not found with id " + id));
    }

    private String errorMessage(RestClientResponseException e) {
        try {
            Map<?, ?> body = e.getResponseBodyAs(Map.class);
            if (body != null && body.get("message") != null) {
                return String.valueOf(body.get("message"));
            }
        } catch (RuntimeException ignored) {
            // fall through to the generic message
        }
        return "HTTP " + e.getStatusCode().value();
    }

    private RestClient buildClient(String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(2000);
        requestFactory.setReadTimeout(5000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
