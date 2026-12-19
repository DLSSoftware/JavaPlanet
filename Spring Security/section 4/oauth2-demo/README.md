# OAuth2 Fundamentals and Architecture - Third-Party Application Authorization System

Spring Boot 3.3.x | Java 17 | Maven | MySQL 8.x | Port 8080

## Run
1. Start MySQL (user `root`, password `root` - change in `application.properties` if different).
   The database `oauth2_demo` is created automatically.
2. `mvn spring-boot:run`

## Endpoints (all JSON, test in Postman)

| # | Method | URL | Role |
|---|--------|-----|------|
| 1 | POST | http://localhost:8080/api/users | Register resource owner |
| 2 | POST | http://localhost:8080/api/clients | Register third-party client |
| 3 | POST | http://localhost:8080/api/resources | Owner adds protected data |
| 4 | POST | http://localhost:8080/oauth/authorize | User login + consent -> code |
| 5 | POST | http://localhost:8080/oauth/token | Code -> access token |
| 6 | GET  | http://localhost:8080/api/resources | Client reads data with Bearer token |

## Payloads
1. `{"username":"rahul","password":"rahul@123","email":"rahul@example.com"}`
2. `{"name":"PhotoPrint App","redirectUri":"http://localhost:3000/callback","scopes":"profile photos"}`
3. `{"username":"rahul","scope":"profile","title":"My Profile","content":"Name: Rahul, City: Hyderabad"}`
   `{"username":"rahul","scope":"photos","title":"Holiday Album","content":"goa-1.jpg, goa-2.jpg"}`
   `{"username":"rahul","scope":"contacts","title":"Phone Book","content":"Not shared with PhotoPrint"}`
4. `{"clientId":"<clientId>","redirectUri":"http://localhost:3000/callback","scope":"profile photos","username":"rahul","password":"rahul@123","approve":"true","state":"xyz123"}`
5. `{"grant_type":"authorization_code","code":"<code>","clientId":"<clientId>","clientSecret":"<clientSecret>","redirectUri":"http://localhost:3000/callback"}`
6. Header: `Authorization: Bearer <access_token>`  (no body)
