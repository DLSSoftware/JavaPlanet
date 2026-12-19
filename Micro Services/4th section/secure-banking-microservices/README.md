# Secure Banking Microservices Application
Topic: Secrets Management and Secure Configuration (Spring Boot 3.3.x, Java 17, MySQL 8.x)

## Services
| Service | Port | Database |
|---|---|---|
| account-service | 8081 | bank_account_db |
| transaction-service | 8082 | bank_transaction_db |

## Before running
1. Start MySQL 8.x (databases are created automatically).
2. Open `secrets.properties` in BOTH services and set `DB_PASSWORD` to your MySQL password.
   (`INTERNAL_API_KEY` must be identical in both files.)
3. Run each service from inside its own folder:
       cd account-service && mvn spring-boot:run
       cd transaction-service && mvn spring-boot:run
   (In an IDE, set the working directory to the service folder so secrets.properties is found.)

## Endpoints and payloads
POST http://localhost:8081/api/accounts
{"holderName":"Ravi Kumar","nationalId":"123456789012","pin":"4321","balance":50000.00}

POST http://localhost:8081/api/accounts
{"holderName":"Sita Devi","nationalId":"987654321098","pin":"1234","balance":10000.00}

GET  http://localhost:8081/api/accounts
GET  http://localhost:8081/api/accounts/{accountNumber}

POST http://localhost:8081/api/accounts/{accountNumber}/verify-pin
{"pin":"4321"}

POST http://localhost:8082/api/transactions/transfer
{"fromAccount":"<ACC...>","toAccount":"<ACC...>","amount":2500.00}

GET  http://localhost:8082/api/transactions
GET  http://localhost:8082/api/transactions/account/{accountNumber}

## Secret protection checks
POST http://localhost:8081/api/accounts/internal/transfer?from=<ACC>&to=<ACC>&amount=10   (no header -> 401)
GET  http://localhost:8081/actuator/env          (secret values are shown as ******)
GET  http://localhost:8081/actuator/configprops  (secret values are shown as ******)
SQL: SELECT account_number, national_id_encrypted, pin_hash FROM bank_account_db.accounts;
