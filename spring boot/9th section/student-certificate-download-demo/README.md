# Student Certificate Download (REST)

Setup: MySQL running on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (database student_certificate_db is created automatically)

| Method | URL | Body | Where |
|--------|-----|------|-------|
| POST | http://localhost:8080/students | raw JSON: {"name":"Ravi","email":"ravi@mail.com","course":"Java Full Stack"} | Postman |
| POST | http://localhost:8080/students/1/certificate | form-data: file (File, PDF only) | Postman |
| GET  | http://localhost:8080/students/1/certificate/download | - | Browser (file is saved) |
| GET  | http://localhost:8080/students/1/certificate/view | - | Browser (opens PDF) |
| GET  | http://localhost:8080/students/1 | - | Browser/Postman |
| GET  | http://localhost:8080/students | - | Browser/Postman |
