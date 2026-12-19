# Online Shopping Security System - SecurityFilterChain and Custom Filters

Run: database shop_db is auto-created. Start with `mvn spring-boot:run`

EVERY request needs the header:  X-API-KEY: SHOP-KEY-12345
Rate limit: 10 requests per 60 seconds per IP (change in application.properties)
Logins (Basic Auth): customer1 / cust123 (CUSTOMER), admin / admin123 (ADMIN)

GET  http://localhost:8080/api/products            (API key only, no login)
GET  http://localhost:8080/api/products/1          (API key only, no login)
POST http://localhost:8080/api/products            (ADMIN)
  {"name":"Keyboard","price":1499.00,"stock":30}
POST http://localhost:8080/api/orders              (CUSTOMER)
  {"productId":1,"quantity":2}
GET  http://localhost:8080/api/orders/my           (CUSTOMER)
GET  http://localhost:8080/api/orders              (ADMIN)

Filter order: RequestLoggingFilter -> RateLimitFilter -> ApiKeyFilter -> BasicAuthenticationFilter
