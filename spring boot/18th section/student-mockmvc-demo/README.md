# student-mockmvc-demo (18.3 Controller Testing)

Run the MockMvc controller tests (no database needed):
    mvn test

Run the application (MySQL must be running; update username/password in application.properties):
    mvn spring-boot:run

## Endpoints (Postman) - base URL http://localhost:8080

POST   /students          body: {"name":"Ravi","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
DELETE /students/1
