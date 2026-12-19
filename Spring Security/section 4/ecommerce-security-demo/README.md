# E-Commerce Microservices Secured with OAuth2 + JWT (Keycloak)

| Component         | Port | Database    |
|-------------------|------|-------------|
| Keycloak          | 8180 | -           |
| api-gateway       | 8080 | -           |
| customer-service  | 8081 | customer_db |
| product-service   | 8082 | product_db  |
| order-service     | 8083 | order_db    |
| payment-service   | 8084 | payment_db  |

## Run
1. Start MySQL 8.x (root / root, or edit each application.properties). Databases are created automatically.
2. `docker compose up -d`   (Keycloak + realm `ecommerce-realm`)
3. `mvn clean package -DskipTests`
4. Start every service in its own terminal:
   `mvn -pl customer-service spring-boot:run` (same for product-service, payment-service, order-service, api-gateway)

## Users
| user   | password | role     |
|--------|----------|----------|
| admin1 | admin123 | ADMIN    |
| john   | john123  | CUSTOMER |

## Get a token (POST, x-www-form-urlencoded)
http://localhost:8180/realms/ecommerce-realm/protocol/openid-connect/token
client_id=ecommerce-client | grant_type=password | username=admin1 | password=admin123

Use it as Bearer token on every call below. ALL calls go through the gateway (port 8080).

## Endpoints
| Method | URL                                   | Allowed            |
|--------|---------------------------------------|--------------------|
| POST   | /api/customers                        | ADMIN              |
| GET    | /api/customers, /api/customers/{id}   | any logged-in user |
| POST   | /api/products                         | ADMIN              |
| GET    | /api/products, /api/products/{id}     | any logged-in user |
| DELETE | /api/products/{id}                    | ADMIN              |
| POST   | /api/orders                           | CUSTOMER, ADMIN    |
| GET    | /api/orders                           | ADMIN: all, CUSTOMER: own |
| POST   | /api/payments                         | any logged-in user |
| GET    | /api/payments                         | ADMIN              |
| GET    | /api/payments/order/{orderId}         | any logged-in user |

## Payloads
POST /api/customers  { "name": "John Doe", "email": "john@example.com", "phone": "9876543210" }
POST /api/products   { "name": "Laptop", "price": 55000.00, "stock": 25 }
POST /api/orders     { "customerId": 1, "productId": 1, "quantity": 2 }
POST /api/payments   { "orderId": 1, "amount": 110000.00, "method": "CARD" }
