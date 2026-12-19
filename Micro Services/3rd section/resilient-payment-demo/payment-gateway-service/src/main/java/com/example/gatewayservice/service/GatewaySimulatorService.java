package com.example.gatewayservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

// A fake external payment provider whose behaviour we can change while the demo is running:
//   NORMAL : every payment is approved
//   FAIL   : every call returns 500
//   SLOW   : every call takes 5 seconds
//   FLAKY  : only every 3rd call succeeds, the others return 503
@Service
public class GatewaySimulatorService {

    private static final Logger log = LoggerFactory.getLogger(GatewaySimulatorService.class);
    private static final Set<String> MODES = Set.of("NORMAL", "FAIL", "SLOW", "FLAKY");

    private volatile String mode = "NORMAL";
    private final AtomicInteger totalCalls = new AtomicInteger();

    public Map<String, Object> charge(Map<String, Object> request) {
        int call = totalCalls.incrementAndGet();
        String currentMode = mode;
        log.info("Gateway call #{} in mode {} for order {}", call, currentMode, request.get("orderId"));

        switch (currentMode) {
            case "FAIL":
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Payment gateway internal error");
            case "SLOW":
                sleep(5000);
                break;
            case "FLAKY":
                if (call % 3 != 0) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                            "Payment gateway temporarily unavailable");
                }
                break;
            default:
                break;
        }

        if (request.get("amount") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount is required");
        }
        BigDecimal amount = new BigDecimal(String.valueOf(request.get("amount")));

        Map<String, Object> response = new LinkedHashMap<>();
        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            response.put("status", "DECLINED");
            response.put("reason", "Amount exceeds the gateway limit of 100000");
        } else {
            response.put("status", "APPROVED");
            response.put("transactionId", "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return response;
    }

    public String setMode(String newMode) {
        String normalized = newMode == null ? "" : newMode.trim().toUpperCase();
        if (!MODES.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported mode '" + newMode + "'. Use NORMAL, FAIL, SLOW or FLAKY");
        }
        this.mode = normalized;
        return normalized;
    }

    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("mode", mode);
        status.put("totalCalls", totalCalls.get());
        return status;
    }

    public void reset() {
        this.mode = "NORMAL";
        this.totalCalls.set(0);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
