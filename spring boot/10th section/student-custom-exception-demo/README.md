# Student Custom Exception Demo

Setup: MySQL on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (database student_exception_db is created automatically)

| Method | URL | Body (raw JSON) | Expected |
|--------|-----|-----------------|----------|
| POST   | http://localhost:8080/students | {"name":"Ravi","email":"ravi@mail.com","course":"Java Full Stack"} | 201 |
| GET    | http://localhost:8080/students | - | 200 |
| GET    | http://localhost:8080/students/1 | - | 200 |
| PUT    | http://localhost:8080/students/1 | {"name":"Ravi Kumar","email":"ravi.kumar@mail.com","course":"Spring Boot"} | 200 |
| DELETE | http://localhost:8080/students/1 | - | 200 |
| GET    | http://localhost:8080/students/999 | - | 404 StudentNotFoundException |
| PUT    | http://localhost:8080/students/999 | same JSON as above | 404 |
| DELETE | http://localhost:8080/students/999 | - | 404 |
