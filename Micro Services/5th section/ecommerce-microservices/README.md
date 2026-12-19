# Full-Stack E-Commerce Platform (Spring Boot Microservices + React)

| Service | Port | Database (MySQL) |
|---|---|---|
| user-service | 8081 | ecom_user |
| product-service | 8082 | ecom_product |
| inventory-service | 8083 | ecom_inventory |
| payment-service | 8084 | ecom_payment |
| order-service | 8085 | ecom_order |
| frontend (React + Vite) | 5173 | - |

## Setup
1. Install JDK 17, Maven, MySQL 8.x, Node.js 18+.
2. MySQL user/password is `root` / `root` in each `application.properties` - change it to yours.
   Databases are created automatically (`createDatabaseIfNotExist=true`).
3. Start the four services first (user, product, inventory, payment), then order-service:
   `cd <service> && mvn spring-boot:run`
4. Frontend: `cd frontend && npm install && npm run dev` -> http://localhost:5173

Sample products (ids 1-3) and stock are inserted automatically on first start.

## Where to run what
- Browser (GET only): http://localhost:8082/api/products , http://localhost:8083/api/inventory/1 , http://localhost:5173
- Postman (POST / PUT / DELETE): everything else below, Body -> raw -> JSON.

## User Service (8081)
POST http://localhost:8081/api/users/register
{ "name": "Ravi", "email": "ravi@example.com", "password": "secret123", "address": "Hyderabad" }

POST http://localhost:8081/api/users/login
{ "email": "ravi@example.com", "password": "secret123" }

GET  http://localhost:8081/api/users/1
GET  http://localhost:8081/api/users

## Product Service (8082)
POST http://localhost:8082/api/products
{ "name": "Laptop Bag", "description": "15 inch bag", "price": 1499.00, "category": "Accessories" }

GET    http://localhost:8082/api/products
GET    http://localhost:8082/api/products?category=Electronics
GET    http://localhost:8082/api/products/1
PUT    http://localhost:8082/api/products/1   (same body as POST)
DELETE http://localhost:8082/api/products/4

## Inventory Service (8083)
POST http://localhost:8083/api/inventory     (create / update stock)
{ "productId": 4, "quantity": 25 }

GET http://localhost:8083/api/inventory/1
PUT http://localhost:8083/api/inventory/1/reserve?quantity=2
PUT http://localhost:8083/api/inventory/1/release?quantity=2

## Payment Service (8084)
POST http://localhost:8084/api/payments
{ "userId": 1, "amount": 1598.00, "method": "UPI" }

GET http://localhost:8084/api/payments/1
GET http://localhost:8084/api/payments/user/1

(Simulated gateway: amount above 100000 -> status FAILED, otherwise SUCCESS)

## Order Service (8085) - the orchestrator
POST http://localhost:8085/api/orders
{
  "userId": 1,
  "paymentMethod": "CARD",
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ]
}

GET http://localhost:8085/api/orders/1
GET http://localhost:8085/api/orders/user/1
GET http://localhost:8085/api/orders

Failure tests:
- Quantity larger than stock (e.g. productId 1, quantity 500) -> 409 Insufficient stock, nothing is charged
- Order total above 100000 -> order saved as PAYMENT_FAILED and the reserved stock is released
