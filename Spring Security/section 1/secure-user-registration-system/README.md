# Secure User Registration System (Spring Security - Topic 06)

Password Encoding and BCrypt: store and verify passwords using BCrypt hashing.

Requirements: JDK 17, Maven, MySQL 8.x on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database secure_registration_db is created automatically.
BCrypt cost factor: app.security.bcrypt-strength (default 12).

Run:  mvn spring-boot:run     (http://localhost:8080)

## Sample users (created at first start)
| Username | Password    | Hash in MySQL                        |
|----------|-------------|--------------------------------------|
| demo     | Demo@1234   | $2a$12$... (current cost)            |
| legacy   | Legacy@123  | $2a$04$... (old weak cost, upgraded at first login) |

## Endpoints
| Method | URL                       | Login          | Where to run        |
|--------|---------------------------|----------------|---------------------|
| GET    | /api/public/info          | No             | Browser or Postman  |
| POST   | /api/auth/register        | No             | Postman             |
| POST   | /api/auth/login           | No (body has credentials) | Postman  |
| POST   | /api/public/hash-demo     | No             | Postman             |
| GET    | /api/users/me             | Basic Auth     | Postman             |
| PUT    | /api/users/me/password    | Basic Auth     | Postman             |

## Payloads (Body > raw > JSON)

POST /api/auth/register
{
  "fullName": "Kiran Das",
  "username": "kiran",
  "email": "kiran@example.com",
  "password": "Kiran@2026"
}

POST /api/auth/login
{
  "username": "kiran",
  "password": "Kiran@2026"
}

POST /api/public/hash-demo
{
  "password": "Kiran@2026"
}

PUT /api/users/me/password   (Basic Auth: kiran / Kiran@2026)
{
  "currentPassword": "Kiran@2026",
  "newPassword": "NewKiran@2027"
}

## See the hashes in MySQL
SELECT username, password FROM secure_registration_db.app_users;
