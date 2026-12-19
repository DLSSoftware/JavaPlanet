# Secure Employee Portal (Spring Security - Topic 02)

Spring Security Architecture and Internal Working: shows how security filters
intercept and process employee requests.

Requirements: JDK 17, Maven, MySQL 8.x on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database employee_portal is created automatically.

Run:  mvn spring-boot:run     (http://localhost:8080)
Watch the IDE/terminal console while calling the URLs: it prints the filters in order.

## Sample users (created at first start)
| Username | Password     | Role     |
|----------|--------------|----------|
| admin    | Admin@123    | ADMIN    |
| manager  | Manager@123  | MANAGER  |
| john     | John@123     | EMPLOYEE |

## Endpoints (all tested in Postman; use Authorization > Basic Auth)
| Method | URL                                | Who can access           |
|--------|------------------------------------|--------------------------|
| GET    | /api/public/info                   | Everyone (also browser)  |
| POST   | /api/auth/register                 | Everyone                 |
| GET    | /api/portal/whoami                 | EMPLOYEE, MANAGER, ADMIN |
| GET    | /api/portal/employee/dashboard     | EMPLOYEE, MANAGER, ADMIN |
| GET    | /api/portal/manager/reports        | MANAGER, ADMIN           |
| GET    | /api/portal/admin/employees        | ADMIN                    |
| GET    | /api/security/filter-chain         | Any logged-in user       |

## Register payload
POST http://localhost:8080/api/auth/register  (Body > raw > JSON)
{
  "fullName": "Priya Sharma",
  "username": "priya",
  "password": "Priya@123",
  "email": "priya@company.com",
  "department": "HR"
}
