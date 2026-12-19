# Employee and Department Management System
## Service-to-Service Communication using RestClient and WebClient

| Service            | Port | Database       | Notes                                   |
|--------------------|------|----------------|-----------------------------------------|
| department-service | 8081 | department_db  | owns departments                        |
| employee-service   | 8082 | employee_db    | calls department-service (RestClient + WebClient) |

## Run
1. Set your MySQL username/password in each `src/main/resources/application.properties`
   (databases are created automatically).
2. In the project root: `mvn clean install -DskipTests`
3. Start department-service first, then employee-service:
   - `cd department-service && mvn spring-boot:run`
   - `cd employee-service && mvn spring-boot:run`

## URLs and payloads (Postman)

### Department service (8081)
- POST http://localhost:8081/api/departments
  `{ "name": "Engineering", "location": "Hyderabad" }`
  `{ "name": "Human Resources", "location": "Bengaluru" }`
- GET  http://localhost:8081/api/departments
- GET  http://localhost:8081/api/departments/1

### Employee service (8082)
- POST http://localhost:8082/api/employees   (RestClient validates the department)
  `{ "name": "Ravi Kumar", "email": "ravi@example.com", "designation": "Software Engineer", "departmentId": 1 }`
  `{ "name": "Anitha Reddy", "email": "anitha@example.com", "designation": "HR Manager", "departmentId": 2 }`
- GET  http://localhost:8082/api/employees
- GET  http://localhost:8082/api/employees/1
- GET  http://localhost:8082/api/employees/department/1
- GET  http://localhost:8082/api/employees/1/details                (RestClient)
- GET  http://localhost:8082/api/employees/1/details-reactive       (WebClient)
- GET  http://localhost:8082/api/employees/with-departments         (WebClient)

## Error cases
- POST employee with departmentId 99  -> 400 "Department not found with id 99"
- GET  employee details for unknown id -> 404 "Employee not found"
- stop department-service              -> 503 "Department service is unavailable"
