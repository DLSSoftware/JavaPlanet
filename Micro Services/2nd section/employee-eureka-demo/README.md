# Employee Service Discovery System (Netflix Eureka)

| Service            | Port | Database       | Role                                   |
|--------------------|------|----------------|----------------------------------------|
| eureka-server      | 8761 | -              | service registry (dashboard)           |
| department-service | 8081 | department_db  | registers itself as DEPARTMENT-SERVICE |
| employee-service   | 8082 | employee_db    | discovers department-service by name   |

## Run (in this order)
1. Set your MySQL username/password in the application.properties of department-service and employee-service.
2. `mvn clean install -DskipTests`
3. `cd eureka-server && mvn spring-boot:run`        -> http://localhost:8761
4. `cd department-service && mvn spring-boot:run`
5. `cd employee-service && mvn spring-boot:run`
6. Open http://localhost:8761 and check both services are registered.

Optional second department instance (to see load balancing):
`cd department-service && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083`

## URLs and payloads
- POST http://localhost:8081/api/departments
  `{ "name": "Engineering", "location": "Hyderabad" }`
  `{ "name": "Human Resources", "location": "Bengaluru" }`
- POST http://localhost:8082/api/employees
  `{ "name": "Ravi Kumar", "email": "ravi@example.com", "designation": "Software Engineer", "departmentId": 1 }`
  `{ "name": "Anitha Reddy", "email": "anitha@example.com", "designation": "HR Manager", "departmentId": 2 }`
- GET http://localhost:8082/api/employees
- GET http://localhost:8082/api/employees/1
- GET http://localhost:8082/api/employees/department/1
- GET http://localhost:8082/api/employees/1/details
- GET http://localhost:8082/api/employees/department-instance
- GET http://localhost:8082/api/employees/discovery
