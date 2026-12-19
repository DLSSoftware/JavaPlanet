# E-Commerce Service Decomposition using DDD

Three microservices = three bounded contexts, each with its own MySQL database.

| Service           | Port | Database    | Owns                          |
|-------------------|------|-------------|-------------------------------|
| customer-service  | 8081 | customer_db | customers                     |
| product-service   | 8082 | product_db  | products, price, stock        |
| order-service     | 8083 | order_db    | orders (stores IDs only)      |

## Run
1. Set your MySQL username/password in each `src/main/resources/application.properties`
   (databases are created automatically).
2. In the project root: `mvn clean install -DskipTests`
3. Start in this order (three terminals):
   - `cd customer-service && mvn spring-boot:run`
   - `cd product-service  && mvn spring-boot:run`
   - `cd order-service    && mvn spring-boot:run`

## URLs and payloads (Postman)

### Customer service (8081)
- POST http://localhost:8081/api/customers
  `{ "name": "Ravi Kumar", "email": "ravi@example.com", "address": "Hyderabad" }`
- GET  http://localhost:8081/api/customers
- GET  http://localhost:8081/api/customers/1

### Product service (8082)
- POST http://localhost:8082/api/products
  `{ "name": "Laptop", "category": "Electronics", "price": 55000.00, "stock": 10 }`
  `{ "name": "Wireless Mouse", "category": "Accessories", "price": 799.00, "stock": 50 }`
- GET  http://localhost:8082/api/products
- GET  http://localhost:8082/api/products/1
- POST http://localhost:8082/api/products/1/reduce-stock?quantity=1   (used internally by order-service)

### Order service (8083)
- POST http://localhost:8083/api/orders
  `{ "customerId": 1, "productId": 1, "quantity": 2 }`
- GET  http://localhost:8083/api/orders
- GET  http://localhost:8083/api/orders/1
- GET  http://localhost:8083/api/orders/customer/1

## Error cases to try
- customerId that does not exist -> 400 "Customer not found"
- productId that does not exist  -> 400 "Product not found"
- quantity greater than stock    -> 400 "Insufficient stock"
- stop product-service           -> 503 "Product service is unavailable"
