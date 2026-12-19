# Online Banking Web Security System
Security Headers and Web Attack Protection (Spring Boot 3.3, Spring Security 6, MySQL)

## Run
1. Install JDK 17+, Maven 3.9+, MySQL 8.x (running on localhost:3306).
2. Edit `src/main/resources/application.properties` and set your MySQL username/password.
3. `mvn spring-boot:run`  (database `online_banking_db` is created automatically; sample data is inserted on first run)

All /api requests use **HTTP Basic** authentication.

## Users
| Username  | Password | Account | Balance |
|-----------|----------|---------|---------|
| customer1 | cust123  | ACC1001 | 50000.00 |
| customer2 | cust123  | ACC1002 | 25000.00 |

## Endpoints (base URL http://localhost:8080)
| Method | URL | Purpose |
|--------|-----|---------|
| GET  | /api/security-check | Inspect response headers (Postman > Headers tab) |
| GET  | /api/accounts/me | Logged-in customer's account |
| POST | /api/transfers | Transfer money; the remark is sanitized before saving |
| GET  | /api/transfers | Transfers of the logged-in customer |
| GET  | /api/pages/statement | HTML statement page (browser) - cannot be framed |
| GET  | /api/pages/search?keyword=... | HTML page that reflects the keyword (encoded) |
| GET  | /clickjacking-test.html | Attacker page that tries to frame the statement (no login needed) |

## Payload - POST /api/transfers (login: customer1)
```json
{ "toAccount": "ACC1002", "amount": 500, "remark": "Rent" }
```
XSS attempt:
```json
{ "toAccount": "ACC1002", "amount": 100, "remark": "<script>alert('XSS')</script>" }
```
Stored and returned as: `&lt;script&gt;alert(&#39;XSS&#39;)&lt;/script&gt;`

## Header test
Send GET /api/security-check and open the Headers tab. Expected headers:
Content-Security-Policy, X-Frame-Options: DENY, X-Content-Type-Options: nosniff,
Referrer-Policy: no-referrer, Permissions-Policy, Cache-Control: no-cache, no-store.
Strict-Transport-Security appears only when the app is served over HTTPS.

## Clickjacking test
1. In a browser open http://localhost:8080/api/pages/statement and log in as customer1.
2. Open http://localhost:8080/clickjacking-test.html - the frame is blocked ("refused to connect").
3. Browser developer tools > Console shows the X-Frame-Options / frame-ancestors message.

## Reflected XSS test (browser)
http://localhost:8080/api/pages/search?keyword=<script>alert(1)</script>
The page shows the text literally, no popup appears.
