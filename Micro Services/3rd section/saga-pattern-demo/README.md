# Order, Payment and Inventory Management System
## Distributed Transactions Using the Saga Pattern (orchestration)

| Service           | Port | Database            | Role                                    |
|-------------------|------|---------------------|-----------------------------------------|
| order-service     | 8081 | saga_order_db       | saga ORCHESTRATOR, owns orders + saga log |
| inventory-service | 8082 | saga_inventory_db   | reserves / releases stock               |
| payment-service   | 8083 | saga_payment_db     | takes / refunds payments (limit 50000)  |

Saga:  create order -> reserve stock -> take payment -> CONFIRMED
Failure of a step -> compensating transactions in reverse order (refund payment, release stock) -> CANCELLED

## Run (start in this order)
1. Set your MySQL username/password in the three application.properties files.
2. `mvn clean install -DskipTests`
3. `cd inventory-service && mvn spring-boot:run`
4. `cd payment-service && mvn spring-boot:run`
5. `cd order-service && mvn spring-boot:run`

## URLs and payloads
Inventory (8082)
- POST http://localhost:8082/api/inventory/items
  `{ "productName": "Laptop", "unitPrice": 55000.00, "availableQuantity": 10 }`
  `{ "productName": "Wireless Mouse", "unitPrice": 799.00, "availableQuantity": 50 }`
- GET  http://localhost:8082/api/inventory/items
- GET  http://localhost:8082/api/inventory/reservations
- POST http://localhost:8082/api/inventory/failure-mode?releaseFails=true      (test switch)

Payment (8083)
- GET  http://localhost:8083/api/payments
- GET  http://localhost:8083/api/payments/order/1
- POST http://localhost:8083/api/payments/failure-mode?enabled=true            (test switch)

Order (8081)
- POST http://localhost:8081/api/orders
  `{ "customerName": "Ravi Kumar", "productId": 2, "quantity": 2 }`
- GET  http://localhost:8081/api/orders
- GET  http://localhost:8081/api/orders/1
- GET  http://localhost:8081/api/orders/1/saga
- PUT  http://localhost:8081/api/orders/1/cancel
- POST http://localhost:8081/api/orders/1/retry-compensation

## Scenarios
1. Mouse x2                      -> CONFIRMED, stock 50 -> 48
2. Laptop x1 (55000 > limit)     -> payment DECLINED -> stock released -> CANCELLED
3. Mouse x500                    -> REJECTED at the inventory step (nothing to compensate)
4. Unknown productId 99          -> REJECTED
5. Payment failure-mode on       -> payment 500 -> compensation -> CANCELLED
6. Release failure-mode on + Laptop x1 -> COMPENSATION_PENDING, then switch off and retry-compensation -> CANCELLED
7. PUT /cancel on a CONFIRMED order    -> refund + release -> CANCELLED
