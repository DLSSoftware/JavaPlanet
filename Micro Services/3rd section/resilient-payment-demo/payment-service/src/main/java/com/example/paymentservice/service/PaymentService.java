package com.example.paymentservice.service;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class PaymentService {

    private static final Set<String> MODES = Set.of("none", "retry", "circuitbreaker", "timeout", "all");

    private final PaymentRepository paymentRepository;
    private final GatewayClient gatewayClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public PaymentService(PaymentRepository paymentRepository,
                          GatewayClient gatewayClient,
                          CircuitBreakerRegistry circuitBreakerRegistry) {
        this.paymentRepository = paymentRepository;
        this.gatewayClient = gatewayClient;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    // ======================= Local operations =======================

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    // ======================= Payment processing =======================

    public Payment processPayment(Payment request, String mode) {
        String selectedMode = mode == null ? "all" : mode.trim().toLowerCase();
        if (!MODES.contains(selectedMode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported mode '" + mode + "'. Use none, retry, circuitbreaker, timeout or all");
        }
        if (request.getOrderId() == null || request.getOrderId().isBlank()
                || request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "orderId and an amount greater than 0 are required");
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setMethod(request.getMethod() == null ? "CARD" : request.getMethod());
        payment.setCreatedAt(LocalDateTime.now());

        return callGatewayAndSave(payment, selectedMode);
    }

    // A payment that was queued (PENDING_RETRY) can be sent to the gateway again later
    public Payment reprocessPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Payment not found with id " + id));
        if (!"PENDING_RETRY".equals(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only PENDING_RETRY payments can be reprocessed. Current status: " + payment.getStatus());
        }
        return callGatewayAndSave(payment, "all");
    }

    private Payment callGatewayAndSave(Payment payment, String mode) {
        Map<String, Object> chargeRequest = new LinkedHashMap<>();
        chargeRequest.put("orderId", payment.getOrderId());
        chargeRequest.put("amount", payment.getAmount());
        chargeRequest.put("method", payment.getMethod());

        Map<String, Object> response;
        try {
            response = callGateway(chargeRequest, mode);
        } catch (RuntimeException e) {
            // Only happens without a fallback (mode "none") or for unexpected errors
            payment.setStatus("FAILED");
            payment.setMessage("Gateway call failed: " + e.getClass().getSimpleName());
            paymentRepository.save(payment);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Payment gateway call failed (" + e.getClass().getSimpleName() + "). Payment saved as FAILED.");
        }

        applyGatewayResult(payment, response);
        return paymentRepository.save(payment);
    }

    private Map<String, Object> callGateway(Map<String, Object> chargeRequest, String mode) {
        return switch (mode) {
            case "none" -> gatewayClient.chargeWithoutProtection(chargeRequest);
            case "retry" -> gatewayClient.chargeWithRetry(chargeRequest);
            case "circuitbreaker" -> gatewayClient.chargeWithCircuitBreaker(chargeRequest);
            case "timeout" -> await(gatewayClient.chargeWithTimeout(chargeRequest));
            default -> await(gatewayClient.chargeWithAll(chargeRequest));
        };
    }

    private Map<String, Object> await(CompletableFuture<Map<String, Object>> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Interrupted while waiting");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            throw new IllegalStateException(cause == null ? e.getMessage() : cause.toString());
        }
    }

    private void applyGatewayResult(Payment payment, Map<String, Object> response) {
        String gatewayStatus = String.valueOf(response.get("status"));
        switch (gatewayStatus) {
            case "APPROVED":
                payment.setStatus("SUCCESS");
                payment.setTransactionId(String.valueOf(response.get("transactionId")));
                payment.setMessage("Payment approved by the gateway");
                break;
            case "DECLINED":
                payment.setStatus("DECLINED");
                payment.setMessage(String.valueOf(response.get("reason")));
                break;
            default:
                // FALLBACK: the gateway could not be used, so the payment waits to be reprocessed
                payment.setStatus("PENDING_RETRY");
                payment.setMessage("Gateway not available (" + response.get("reason")
                        + "). Payment queued for reprocessing.");
                break;
        }
    }

    // ======================= Circuit breaker information =======================

    public Map<String, Object> getResilienceStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String name : List.of("gatewayCb", "paymentGateway")) {
            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(name);
            CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

            Map<String, Object> info = new LinkedHashMap<>();
            info.put("state", circuitBreaker.getState().name());
            info.put("failureRate", metrics.getFailureRate());          // -1 until enough calls were made
            info.put("slowCallRate", metrics.getSlowCallRate());
            info.put("bufferedCalls", metrics.getNumberOfBufferedCalls());
            info.put("failedCalls", metrics.getNumberOfFailedCalls());
            info.put("notPermittedCalls", metrics.getNumberOfNotPermittedCalls());
            result.put(name, info);
        }
        return result;
    }

    public Map<String, Object> resetCircuitBreakers() {
        circuitBreakerRegistry.circuitBreaker("gatewayCb").reset();
        circuitBreakerRegistry.circuitBreaker("paymentGateway").reset();
        return getResilienceStatus();
    }
}
