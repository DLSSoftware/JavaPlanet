# 13.1 Logging Fundamentals - Student CRUD

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_logging_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Watch the console and the file `logs/student-app.log` while calling the APIs

## Endpoints (Postman)

POST   http://localhost:8080/students
{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack"
}

GET    http://localhost:8080/students
GET    http://localhost:8080/students/1

PUT    http://localhost:8080/students/1
{
  "name": "Ravi Kumar",
  "email": "ravi.kumar@example.com",
  "course": "Spring Boot"
}

DELETE http://localhost:8080/students/1

## Try these to see WARN logs
- POST the same email twice  -> WARN "email already exists"
- GET http://localhost:8080/students/999 -> WARN "Student not found"

## Change log levels without code
Edit application.properties, e.g. logging.level.com.example.logging=INFO
(hides DEBUG lines) or =TRACE (shows everything).
