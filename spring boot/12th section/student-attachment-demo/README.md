# 12.3 Email Attachments - Student Report

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_attachment_db;`
2. Edit `src/main/resources/application.properties`:
   - MySQL username / password
   - `spring.mail.username`, `spring.mail.password` (Gmail App Password), `app.mail.from`
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)

## Endpoints

### 1. Add students (Postman) - add 2 or 3 first
POST http://localhost:8080/students
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack",
  "department": "CSE",
  "marks": 85
}

### 2. List students (browser or Postman)
GET http://localhost:8080/students

### 3. Download the report in the browser (preview of the attachment)
GET http://localhost:8080/students/report/download

### 4. Generate the report and email it as an attachment (Postman)
POST http://localhost:8080/students/report/email
Content-Type: application/json

{
  "to": "receiver@example.com"
}
