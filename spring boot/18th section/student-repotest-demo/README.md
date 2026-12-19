# student-repotest-demo (18.4 Repository Testing)

Prerequisite: MySQL running locally. Update username/password in
  src/main/resources/application.properties   (real database: studentdb)
  src/test/resources/application-test.properties (test database: studentdb_test)

Run the repository tests (uses the MySQL test database studentdb_test, created automatically):
    mvn test

Run the application:
    mvn spring-boot:run

## Endpoints (Postman) - base URL http://localhost:8080

POST   /students                      body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
GET    /students/department/CSE
GET    /students/search?name=ravi
DELETE /students/1
