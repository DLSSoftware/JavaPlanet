# Student Management REST API (First RESTful Microservice)

Spring Boot 3.3 | Java 17 | Spring Data JPA | MySQL

## Run
1. Start MySQL and set your username/password in `src/main/resources/application.properties`
   (database `student_db` is created automatically).
2. `mvn spring-boot:run`  -> http://localhost:8080

## Endpoints (test in Postman, base URL http://localhost:8080)

| Method | URL                      | Body        | Result            |
|--------|--------------------------|-------------|-------------------|
| POST   | /api/students            | JSON        | 201 Created       |
| GET    | /api/students            | -           | 200 list          |
| GET    | /api/students/{id}       | -           | 200 / 404         |
| PUT    | /api/students/{id}       | JSON        | 200 / 404         |
| DELETE | /api/students/{id}       | -           | 200 / 404         |

### POST payloads (Content-Type: application/json)
```json
{ "name": "Ravi Kumar", "email": "ravi@example.com", "department": "Computer Science", "age": 21 }
```
```json
{ "name": "Anitha Reddy", "email": "anitha@example.com", "department": "Electronics", "age": 20 }
```

### PUT payload (PUT /api/students/1)
```json
{ "name": "Ravi Kumar", "email": "ravi.kumar@example.com", "department": "Information Technology", "age": 22 }
```
