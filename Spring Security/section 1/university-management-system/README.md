# University Management System (Spring Security - Topic 04)

Authentication vs Authorization: authenticate users and authorize Admin, Faculty and Student access.

Requirements: JDK 17, Maven, MySQL 8.x on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database university_db is created automatically.

Run:  mvn spring-boot:run     (http://localhost:8080)

## Sample users (created at first start)
| Username | Password     | Role    |
|----------|--------------|---------|
| admin    | Admin@123    | ADMIN   |
| faculty  | Faculty@123  | FACULTY |
| student  | Student@123  | STUDENT |
| nina     | Nina@123     | STUDENT |

## Endpoints (use Postman: Authorization > Basic Auth)
| Method | URL                     | Who can access                                  |
|--------|-------------------------|-------------------------------------------------|
| GET    | /api/public/info        | Everyone (also browser)                         |
| POST   | /api/auth/register      | Everyone (creates a STUDENT)                    |
| GET    | /api/auth/me            | Any logged-in user                              |
| GET    | /api/profiles/{username}| ADMIN, FACULTY: any profile; STUDENT: own only  |
| GET    | /api/student/dashboard  | STUDENT                                         |
| GET    | /api/student/courses    | STUDENT                                         |
| GET    | /api/faculty/courses    | FACULTY, ADMIN                                  |
| POST   | /api/faculty/courses    | FACULTY, ADMIN                                  |
| GET    | /api/faculty/students   | FACULTY, ADMIN                                  |
| GET    | /api/admin/users        | ADMIN                                           |
| POST   | /api/admin/users        | ADMIN                                           |

## Register payload
POST http://localhost:8080/api/auth/register  (Body > raw > JSON)
{
  "fullName": "Kiran Das",
  "username": "kiran",
  "password": "Kiran@123",
  "email": "kiran@university.edu",
  "department": "Mathematics"
}

## Admin creates a faculty account
POST http://localhost:8080/api/admin/users   (login as admin)
{
  "fullName": "Dr. Meera Iyer",
  "username": "meera",
  "password": "Meera@123",
  "email": "meera@university.edu",
  "department": "Physics",
  "role": "FACULTY"
}

## Faculty creates a course
POST http://localhost:8080/api/faculty/courses   (login as faculty)
{
  "code": "CS301",
  "name": "Database Systems",
  "credits": 3
}
