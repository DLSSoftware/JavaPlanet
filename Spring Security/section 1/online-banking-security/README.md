# Online Banking Login System (Spring Security - Topic 01)

Requirements: JDK 17, Maven, MySQL 8.x running on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database banking_db is created automatically.

Run:  mvn spring-boot:run     (server starts on http://localhost:8080)

## Endpoints

| Method | URL                  | Login needed     | Where to run         |
|--------|----------------------|------------------|----------------------|
| POST   | /api/auth/register   | No               | Postman              |
| GET    | /api/public/info     | No               | Browser or Postman   |
| GET    | /api/account/profile | Yes (Basic Auth) | Postman              |
| GET    | /api/account/balance | Yes (Basic Auth) | Postman              |
| GET    | /login               | -                | Browser (login page) |

## Register payload
POST http://localhost:8080/api/auth/register   (Body > raw > JSON)

{
  "fullName": "Ravi Kumar",
  "username": "ravi",
  "password": "Ravi@123",
  "email": "ravi@example.com"
}

## Login test (Postman)
GET http://localhost:8080/api/account/balance
Authorization tab > Basic Auth > Username: ravi, Password: Ravi@123
