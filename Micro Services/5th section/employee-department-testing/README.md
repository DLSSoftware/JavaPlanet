# Employee and Department Service Testing
Topic: Unit and Integration Testing for Spring Boot Microservices (Spring Boot 3.3.x, Java 17, MySQL 8.x)

| Service | Port | Database | Test database |
|---|---|---|---|
| department-service | 8081 | department_db | department_test_db |
| employee-service | 8082 | employee_db | employee_test_db |

Databases are created automatically. MySQL user/password default to root/root.
Change them in application.yml / application-test.yml, or set DB_USERNAME and DB_PASSWORD environment variables.

## Run the tests (MySQL must be running)
    cd department-service && mvn test
    cd employee-service   && mvn test

Test kinds
- Unit tests (Mockito, no Spring, no database): *ServiceTest, DepartmentClientTest
- Web layer tests (@WebMvcTest + MockMvc, mocked service): *ControllerTest
- Repository tests (@DataJpaTest, MySQL test database): *RepositoryTest
- Integration tests (@SpringBootTest, MySQL test database): *IntegrationTest

## Run the applications
    cd department-service && mvn spring-boot:run
    cd employee-service   && mvn spring-boot:run

## URLs and payloads
POST http://localhost:8081/api/departments   {"name":"Engineering","location":"Hyderabad"}
POST http://localhost:8081/api/departments   {"name":"HR","location":"Bengaluru"}
GET  http://localhost:8081/api/departments
GET  http://localhost:8081/api/departments/1
PUT  http://localhost:8081/api/departments/1 {"name":"Engineering","location":"Chennai"}
DELETE http://localhost:8081/api/departments/2

POST http://localhost:8082/api/employees     {"name":"Ravi Kumar","email":"ravi@example.com","position":"Developer","departmentId":1}
POST http://localhost:8082/api/employees     {"name":"Sita Devi","email":"sita@example.com","position":"Tester","departmentId":1}
GET  http://localhost:8082/api/employees
GET  http://localhost:8082/api/employees/1
GET  http://localhost:8082/api/employees/department/1
PUT  http://localhost:8082/api/employees/1   {"name":"Ravi Kumar","position":"Senior Developer","departmentId":1}
DELETE http://localhost:8082/api/employees/2

Error checks: departmentId 99 -> 400, same email twice -> 409, department-service stopped -> 503
