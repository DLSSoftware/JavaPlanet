# student-integration-demo (18.5 Integration Testing)

Prerequisite: MySQL running locally. Update username/password in
  src/main/resources/application.properties        (real database: studentdb)
  src/test/resources/application-test.properties   (test database: studentdb_test)

Run the integration tests (uses the MySQL test database studentdb_test, created automatically):
    mvn test

Run the application:
    mvn spring-boot:run

## Endpoints (Postman) - base URL http://localhost:8080

POST   /students                      body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
GET    /students/department/CSE
GET    /students/search?name=ravi
PUT    /students/1                    body: {"name":"Ravi Reddy","email":"ravi@mail.com","department":"IT"}
DELETE /students/1
