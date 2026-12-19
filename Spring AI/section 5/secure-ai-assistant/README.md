# Secure Enterprise AI Assistant
Spring Boot 3.5.0 + Spring AI 1.0.0 + Spring Security + Spring Data JPA + MySQL

## Run
1. Start MySQL 8.x (database `secure_ai_db` is created automatically). Edit username/password in `application.properties` if needed.
2. Set your key:  Windows `set OPENAI_API_KEY=sk-...`  |  Linux/Mac `export OPENAI_API_KEY=sk-...`
3. `mvn spring-boot:run`  (server: http://localhost:8080)

## Demo users (created on first start)  - use Postman > Authorization > Basic Auth
| username  | password   | role     |
|-----------|------------|----------|
| employee1 | emp123     | EMPLOYEE |
| manager1  | manager123 | MANAGER  |
| admin     | admin123   | ADMIN    |

## Endpoints
| Method | URL | Who | Body |
|--------|-----|-----|------|
| POST | /api/auth/register | public | {"username":"priya","password":"priya123","department":"HR"} |
| POST | /api/assistant/ask | any logged-in user | {"question":"How many leave days do I get per year?"} |
| GET  | /api/assistant/history | any logged-in user | - |
| GET  | /api/documents | any logged-in user (only documents allowed for the role) | - |
| POST | /api/documents | MANAGER, ADMIN | {"title":"Team Outing Policy","content":"Team outings are allowed once per quarter with a budget of 2000 INR per person.","requiredRole":"MANAGER"} |
| DELETE | /api/documents/{id} | ADMIN | - |
| GET  | /api/admin/users | ADMIN | - |
| POST | /api/admin/users | ADMIN | {"username":"mgr2","password":"mgr2123","department":"Sales","role":"MANAGER"} |
| GET  | /api/admin/history | ADMIN | - |

## Try this
* employee1 asks "What are the salary bands?"  -> assistant refuses (document never sent to the AI).
* admin asks the same question -> answered from the ADMIN document.
* manager1 POST /api/documents with "requiredRole":"ADMIN" -> 403 Forbidden.
* employee1 GET /api/admin/history -> 403 Forbidden.
* No login -> 401 Unauthorized.
