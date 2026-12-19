# E-Commerce Order and Product Services
## Database per Service Pattern

| Service         | Port | Database         | Owns                           |
|-----------------|------|------------------|--------------------------------|
| product-service | 8081 | dbps_product_db  | products, price, stock         |
| order-service   | 8082 | dbps_order_db    | orders (productId only, no FK) |

Order-service never reads the product database. It uses the product-service REST API.

## Run
1. Set your MySQL username/password in both application.properties files.
2. `mvn clean install -DskipTests`
3. `cd product-service && mvn spring-boot:run`
4. `cd order-service && mvn spring-boot:run`

## URLs and payloads
Product service (8081)
- POST http://localhost:8081/api/products
  `{ "name": "Laptop", "category": "Electronics", "price": 55000.00, "stock": 10 }`
  `{ "name": "Wireless Mouse", "category": "Accessories", "price": 799.00, "stock": 50 }`
- GET  http://localhost:8081/api/products
- GET  http://localhost:8081/api/products/1
- PUT  http://localhost:8081/api/products/1
  `{ "name": "Laptop", "category": "Electronics", "price": 52000.00, "stock": 10 }`
- POST http://localhost:8081/api/products/1/reduce-stock?quantity=1    (used by order-service)
- POST http://localhost:8081/api/products/1/restore-stock?quantity=1   (used by order-service)

Order service (8082)
- POST http://localhost:8082/api/orders
  `{ "customerName": "Ravi Kumar", "productId": 1, "quantity": 2 }`
- GET  http://localhost:8082/api/orders
- GET  http://localhost:8082/api/orders/1
- GET  http://localhost:8082/api/orders/customer/Ravi%20Kumar
- GET  http://localhost:8082/api/orders/1/details
- PUT  http://localhost:8082/api/orders/1/cancel

## Verify the separation in MySQL
```sql
SHOW DATABASES LIKE 'dbps%';
SELECT * FROM dbps_product_db.products;
SELECT * FROM dbps_order_db.orders;
SHOW CREATE TABLE dbps_order_db.orders;   -- no FOREIGN KEY to products
```

## Experiments
- Change the product price (PUT) -> old orders keep priceAtOrderTime, /details shows currentPrice
- Stop product-service -> GET /api/orders still works, POST /api/orders returns 503
- Cancel an order -> product stock goes back up
