# Automated Order Service Testing Suite

Spring Boot 3.3.x | Java 17 | MySQL 8 | Spring Cloud Contract | Testcontainers

## Run the application (needs local MySQL)
1. Edit username/password in `src/main/resources/application.properties`
2. `mvn spring-boot:run`  ->  http://localhost:8080 (database `orderdb` is created automatically)

## Endpoints (Postman)
| Method | URL | Body |
|---|---|---|
| POST | http://localhost:8080/api/orders | `{"customerName":"Ravi","product":"Laptop","quantity":1,"price":500.0}` |
| POST | http://localhost:8080/api/orders | `{"customerName":"Sita","product":"Phone","quantity":2,"price":300.0}` |
| GET | http://localhost:8080/api/orders | - |
| GET | http://localhost:8080/api/orders?status=CREATED | - |
| GET | http://localhost:8080/api/orders/1 | - |
| PUT | http://localhost:8080/api/orders/1/status?status=SHIPPED | - |
| DELETE | http://localhost:8080/api/orders/1 | - |

## Run the tests
- `mvn test` runs everything. Docker Desktop must be running (Testcontainers starts MySQL).
- Contract tests only (no Docker): `mvn test -Dtest="ContractVerifierTest"`
  (generated from `src/test/resources/contracts` into `target/generated-test-sources`).
