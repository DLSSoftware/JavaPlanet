# Centralized Identity and Access Management System (Spring Boot + Keycloak)

## Run
1. Start MySQL 8.x locally (user root / password root, or edit application.properties).
2. `docker compose up -d`  -> Keycloak on http://localhost:8080 (admin / admin), realm `iam-realm` is imported automatically.
3. `mvn spring-boot:run`   -> API on http://localhost:8081

## Users (realm iam-realm, client iam-client)
| user  | password | roles            |
|-------|----------|------------------|
| alice | alice123 | ADMIN, USER      |
| bob   | bob123   | MANAGER, USER    |
| carol | carol123 | USER             |

## 1. Get a token (Postman: POST, Body -> x-www-form-urlencoded)
POST http://localhost:8080/realms/iam-realm/protocol/openid-connect/token
client_id=iam-client | grant_type=password | username=alice | password=alice123
Copy `access_token`, use it as: Authorization -> Bearer Token

## 2. Endpoints (port 8081)
| Method | URL                   | Who                | Body |
|--------|-----------------------|--------------------|------|
| GET    | /api/public/info      | anyone (no token)  | -    |
| GET    | /api/me               | any logged-in user | -    |
| GET    | /api/users            | ADMIN              | -    |
| POST   | /api/clients          | ADMIN              | JSON |
| GET    | /api/clients          | ADMIN, MANAGER     | -    |
| DELETE | /api/clients/{id}     | ADMIN              | -    |

POST /api/clients payload:
{ "clientId": "hr-portal", "name": "HR Portal", "description": "Employee HR application" }
{ "clientId": "payroll-app", "name": "Payroll App", "description": "Salary processing application" }

## Expected results
- no token -> 401 | carol on /api/clients -> 403 | bob POST /api/clients -> 403 | alice everything -> 200/201
