package com.example.paymentservice.service;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Every call to the payment gateway goes through this class.
// The Resilience4j annotations only work when the method is called from ANOTHER bean (here: PaymentService).
@Component
public class GatewayClient {

    private static final Logger log = LoggerFactory.getLogger(GatewayClient.class);
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<Map<String, Object>>() {
            };

    private final RestClient gatewayRestClient;
    private final ExecutorService executor = Executors.newFixedThreadPool(8);

    public GatewayClient(@Value("${gateway.service.url}") String gatewayUrl,
                         @Value("${gateway.connect-timeout}") int connectTimeout,
                         @Value("${gateway.read-timeout}") int readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);   // HTTP level timeout
        requestFactory.setReadTimeout(readTimeout);         // HTTP level timeout

        this.gatewayRestClient = RestClient.builder()
                .baseUrl(gatewayUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
    }

    // ======================= 0. No protection (for comparison) =======================

    public Map<String, Object> chargeWithoutProtection(Map<String, Object> request) {
        return callGateway(request);
    }

    // ======================= 1. RETRY =======================
    // Call again (up to 3 attempts, 500 ms apart) when the gateway fails. The fallback runs when all attempts fail.

    @Retry(name = "gatewayRetry", fallbackMethod = "chargeFallback")
    public Map<String, Object> chargeWithRetry(Map<String, Object> request) {
        return callGateway(request);
    }

    // ======================= 2. CIRCUIT BREAKER =======================
    // After too many failures (or slow calls) the circuit opens and calls fail immediately for 10 seconds.

    @CircuitBreaker(name = "gatewayCb", fallbackMethod = "chargeFallback")
    public Map<String, Object> chargeWithCircuitBreaker(Map<String, Object> request) {
        return callGateway(request);
    }

    // ======================= 3. TIME LIMITER (timeout) =======================
    // Stop waiting after 2 seconds. A time limiter needs an asynchronous result (CompletableFuture).

    @TimeLimiter(name = "gatewayTimeout", fallbackMethod = "chargeFallbackAsync")
    public CompletableFuture<Map<String, Object>> chargeWithTimeout(Map<String, Object> request) {
        return callGatewayAsync(request);
    }

    // ======================= 4. ALL THREE TOGETHER =======================
    // Order of execution: Retry( CircuitBreaker( TimeLimiter( call ) ) )
    // The fallback is declared on @Retry, the outermost one, so it runs only after every attempt has failed.

    @Retry(name = "paymentGateway", fallbackMethod = "chargeFallbackAsync")
    @CircuitBreaker(name = "paymentGateway")
    @TimeLimiter(name = "paymentGateway")
    public CompletableFuture<Map<String, Object>> chargeWithAll(Map<String, Object> request) {
        return callGatewayAsync(request);
    }

    // ======================= Fallbacks =======================

    public Map<String, Object> chargeFallback(Map<String, Object> request, Throwable ex) {
        log.warn("Fallback used for order {} because of {}", request.get("orderId"), ex.toString());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "FALLBACK");
        response.put("reason", describe(ex));
        return response;
    }

    public CompletableFuture<Map<String, Object>> chargeFallbackAsync(Map<String, Object> request, Throwable ex) {
        return CompletableFuture.completedFuture(chargeFallback(request, ex));
    }

    // ======================= The real HTTP call =======================

    private Map<String, Object> callGateway(Map<String, Object> request) {
        log.info("Calling payment gateway for order {} ...", request.get("orderId"));
        return gatewayRestClient.post()
                .uri("/api/gateway/charge")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(MAP_TYPE);
    }

    // The future is completed by hand, so Resilience4j receives the ORIGINAL exception (not a CompletionException)
    private CompletableFuture<Map<String, Object>> callGatewayAsync(Map<String, Object> request) {
        CompletableFuture<Map<String, Object>> future = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(callGateway(request));
            } catch (Throwable ex) {
                future.completeExceptionally(ex);
            }
        });
        return future;
    }

    private String describe(Throwable ex) {
        if (ex instanceof CallNotPermittedException) {
            return "CIRCUIT_OPEN";
        }
        if (ex instanceof java.util.concurrent.TimeoutException) {
            return "TIMEOUT";
        }
        return ex.getClass().getSimpleName();
    }
}
