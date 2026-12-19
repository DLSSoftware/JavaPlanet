# Hospital Management Portal - Form-Based Login Authentication

Run: database hospital_db is auto-created. Start with `mvn spring-boot:run`

Demo accounts: admin / admin123 (ADMIN), drsmith / doctor123 (DOCTOR)

Browser:  http://localhost:8080/login   -> dashboard -> Logout
Postman:
  POST http://localhost:8080/login  (x-www-form-urlencoded: username=admin, password=admin123)
  GET  http://localhost:8080/api/staff
  POST http://localhost:8080/api/staff  (JSON)
    {"fullName":"Nurse Priya","username":"priya","password":"nurse123","role":"NURSE"}
  POST http://localhost:8080/logout
