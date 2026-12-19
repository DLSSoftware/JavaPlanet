# Product and Inventory Management System (OpenFeign)

| Service           | Port | Database      | Notes                                          |
|-------------------|------|---------------|------------------------------------------------|
| product-service   | 8081 | product_db    | owns products                                  |
| inventory-service | 8082 | inventory_db  | owns stock; calls product-service with Feign   |

## Run
1. Set your MySQL username/password in both application.properties files.
2. `mvn clean install -DskipTests`
3. `cd product-service && mvn spring-boot:run`
4. `cd inventory-service && mvn spring-boot:run`

## URLs and payloads
Product service (8081)
- POST http://localhost:8081/api/products
  `{ "name": "Laptop", "category": "Electronics", "price": 55000.00 }`
  `{ "name": "Wireless Mouse", "category": "Accessories", "price": 799.00 }`
- GET  http://localhost:8081/api/products
- GET  http://localhost:8081/api/products/1
- PUT  http://localhost:8081/api/products/1
  `{ "name": "Laptop", "category": "Electronics", "price": 52000.00 }`

Inventory service (8082)
- POST http://localhost:8082/api/inventory           (Feign GET validates the product)
  `{ "productId": 1, "quantity": 25, "location": "Warehouse-A" }`
- POST http://localhost:8082/api/inventory/products  (Feign POST creates the product, then the stock)
  `{ "name": "Keyboard", "category": "Accessories", "price": 1499.00, "quantity": 40, "location": "Warehouse-B" }`
- GET  http://localhost:8082/api/inventory
- GET  http://localhost:8082/api/inventory/1
- GET  http://localhost:8082/api/inventory/1/details
- GET  http://localhost:8082/api/inventory/with-products
- PUT  http://localhost:8082/api/inventory/1/add-stock?quantity=10
- PUT  http://localhost:8082/api/inventory/1/reduce-stock?quantity=5

## Errors to try
- POST inventory with productId 99 -> 400 "Product not found with id 99"
- POST inventory twice for the same product -> 400 "Inventory already exists"
- reduce-stock above available quantity -> 400 "Insufficient stock"
- stop product-service -> 503 "Product service is unavailable"
