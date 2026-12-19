# Online Examination Portal (Spring Security - Topic 03)

Spring Security Configuration with Spring Boot: protects examination pages and resources.

Requirements: JDK 17, Maven, MySQL 8.x on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database exam_portal is created automatically.

Run:  mvn spring-boot:run     (http://localhost:8080)

## Sample users (created at first start)
| Username | Password     | Role    |
|----------|--------------|---------|
| admin    | Admin@123    | ADMIN   |
| teacher  | Teacher@123  | TEACHER |
| student  | Student@123  | STUDENT |

## Endpoints (use Postman: Authorization > Basic Auth)
| Method | URL                 | Who can access           |
|--------|---------------------|--------------------------|
| GET    | /api/public/info    | Everyone (also browser)  |
| POST   | /api/auth/register  | Everyone                 |
| GET    | /api/exams          | STUDENT, TEACHER, ADMIN  |
| GET    | /api/exams/{id}     | STUDENT, TEACHER, ADMIN  |
| POST   | /api/exams          | TEACHER, ADMIN           |
| PUT    | /api/exams/{id}     | TEACHER, ADMIN           |
| DELETE | /api/exams/{id}     | ADMIN (method security)  |
| GET    | /api/admin/users    | ADMIN                    |

## Register payload
POST http://localhost:8080/api/auth/register  (Body > raw > JSON)
{
  "fullName": "Anita Rao",
  "username": "anita",
  "password": "Anita@123",
  "email": "anita@exam.com"
}

## Create / update exam payload (teacher or admin)
POST http://localhost:8080/api/exams
PUT  http://localhost:8080/api/exams/1
{
  "title": "Microservices Test",
  "subject": "Microservices",
  "durationMinutes": 90,
  "totalMarks": 100
}
