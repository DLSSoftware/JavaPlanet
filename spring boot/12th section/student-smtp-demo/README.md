# 12.1 SMTP Configuration - Student Registration Email

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_smtp_db;`
2. Edit `src/main/resources/application.properties`:
   - MySQL username / password
   - `spring.mail.username`, `spring.mail.password` (Gmail App Password), `app.mail.from`
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)

## Endpoints (use Postman)

### 1. Register a student (saves + sends confirmation email)
POST http://localhost:8080/students/register
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack"
}

### 2. Resend confirmation email
POST http://localhost:8080/students/1/resend-email      (no body)

### 3. List students (browser or Postman)
GET http://localhost:8080/students
