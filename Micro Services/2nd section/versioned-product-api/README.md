# Versioned Product Management REST API
## Global Exception Handling and REST API Versioning

Single Spring Boot app, port 8080, MySQL database `versioned_product_db` (created automatically).

## Run
1. Set your MySQL username/password in `src/main/resources/application.properties`.
2. `mvn spring-boot:run`

## Versioning
- URI versioning:   /api/v1/products   and   /api/v2/products
- One URL (GET /api/products/{id}), version chosen by:
  - header        X-API-VERSION: 2
  - parameter     ?version=2
  - media type    Accept: application/vnd.example.product-v2+json
  - nothing       -> version 1

## URLs and payloads
- POST   http://localhost:8080/api/v1/products
  `{ "name": "Laptop", "category": "Electronics", "price": 55000.00, "stock": 10 }`
  `{ "name": "Wireless Mouse", "category": "Accessories", "price": 799.00, "stock": 50 }`
- POST   http://localhost:8080/api/v2/products   (same body, v2 response)
- GET    http://localhost:8080/api/v1/products
- GET    http://localhost:8080/api/v2/products?page=0&size=5
- GET    http://localhost:8080/api/v1/products/1
- GET    http://localhost:8080/api/v2/products/1
- PUT    http://localhost:8080/api/v2/products/1
  `{ "name": "Laptop Pro", "category": "Electronics", "price": 60000.00, "stock": 8 }`
- PATCH  http://localhost:8080/api/v2/products/1/stock?quantity=-3
- DELETE http://localhost:8080/api/v1/products/2   (200 + message)
- DELETE http://localhost:8080/api/v2/products/2   (204 No Content)
- GET    http://localhost:8080/api/products/1 with header X-API-VERSION: 2
- GET    http://localhost:8080/api/products/1?version=2
- GET    http://localhost:8080/api/products/1 with header Accept: application/vnd.example.product-v2+json

## Error cases (all return the same JSON error format)
- GET  /api/v1/products/99                      -> 404
- POST same product name twice                  -> 409
- POST {"name":"","price":-5,"stock":-1}        -> 400 with field errors
- GET  /api/v1/products/abc                     -> 400
- POST with broken JSON                         -> 400
- GET  /api/products/1?version=3                -> 400 unsupported version
- PATCH /api/v2/products/1/stock?quantity=-500  -> 400
- DELETE /api/v1/products                       -> 405
