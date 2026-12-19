# Resilient Payment Processing System
## Circuit Breaker, Retry and Timeout using Resilience4j

| Service                 | Port | Database                  | Role                                                  |
|-------------------------|------|---------------------------|-------------------------------------------------------|
| payment-gateway-service | 8081 | -                         | fake external payment provider (behaviour can change) |
| payment-service         | 8082 | resilience_payment_db     | processes payments, protected by Resilience4j         |

## Run
1. Set your MySQL username/password in payment-service application.properties.
2. `mvn clean install -DskipTests`
3. `cd payment-gateway-service && mvn spring-boot:run`
4. `cd payment-service && mvn spring-boot:run`

## Gateway simulator (8081)
- POST http://localhost:8081/api/gateway/mode?mode=NORMAL   | FAIL | SLOW | FLAKY
- GET  http://localhost:8081/api/gateway/status
- POST http://localhost:8081/api/gateway/reset

## Payment service (8082)
- POST http://localhost:8082/api/payments?mode=all   (none | retry | circuitbreaker | timeout | all)
  `{ "orderId": "ORD-1001", "amount": 2500.00, "method": "CARD" }`
  `{ "orderId": "ORD-1002", "amount": 150000.00, "method": "CARD" }`   (declined: above the gateway limit)
- GET  http://localhost:8082/api/payments
- GET  http://localhost:8082/api/payments/1
- POST http://localhost:8082/api/payments/1/reprocess
- GET  http://localhost:8082/api/payments/resilience/status
- POST http://localhost:8082/api/payments/resilience/reset
- GET  http://localhost:8082/actuator/circuitbreakers

## Experiments
1. NORMAL gateway, mode=all                    -> SUCCESS
2. FLAKY gateway,  mode=none                   -> 502, payment saved as FAILED
3. FLAKY gateway,  mode=retry                  -> SUCCESS after retries (see the gateway console: 3 calls)
4. FAIL gateway,   mode=retry                  -> 3 attempts, then PENDING_RETRY (fallback)
5. FAIL gateway,   mode=circuitbreaker x5      -> circuit OPEN, later calls fail instantly (CIRCUIT_OPEN)
6. SLOW gateway,   mode=timeout                -> PENDING_RETRY after 2 seconds (TIMEOUT)
7. FAIL gateway,   mode=all                    -> retries + circuit breaker + timeout + fallback together
8. Set gateway back to NORMAL, wait 10 s, POST /reprocess -> payment becomes SUCCESS
