# College Administration System - Role-Based Access Control

Run: database college_db is auto-created. Start with `mvn spring-boot:run`

Use Postman > Authorization > Basic Auth.
Accounts: admin/admin123, principal/principal123, faculty1/faculty123, student1/student123

GET  http://localhost:8080/admin/users          (ADMIN)
POST http://localhost:8080/admin/users          (ADMIN)
  {"fullName":"Prof. Rao","username":"rao","password":"rao123","role":"FACULTY"}
GET  http://localhost:8080/principal/reports    (ADMIN, PRINCIPAL)
GET  http://localhost:8080/faculty/classes      (ADMIN, PRINCIPAL, FACULTY)
POST http://localhost:8080/faculty/marks        (FACULTY only)
  {"studentUsername":"student1","subject":"Java","marks":85}
GET  http://localhost:8080/student/profile      (STUDENT)
