# Employee Authentication System (Spring Security - Topic 05)

UserDetails and UserDetailsService: load employee credentials and account details from a database.

Requirements: JDK 17, Maven, MySQL 8.x on localhost:3306.
Edit src/main/resources/application.properties if your MySQL password is not "root".
The database employee_auth_db is created automatically.

Run:  mvn spring-boot:run     (http://localhost:8080)

## Sample users (created at first start)
| Username | Password   | Role     | Account state              | Login result                |
|----------|------------|----------|----------------------------|-----------------------------|
| admin    | Admin@123  | ADMIN    | active                     | 200                         |
| john     | John@123   | EMPLOYEE | active                     | 200                         |
| mike     | Mike@123   | EMPLOYEE | locked                     | 401 Account is locked       |
| dave     | Dave@123   | EMPLOYEE | disabled                   | 401 Account is disabled     |
| eva      | Eva@123    | EMPLOYEE | password (credentials) expired | 401 Password has expired |
| olga     | Olga@123   | EMPLOYEE | account expired            | 401 Account has expired     |

## Endpoints (use Postman: Authorization > Basic Auth)
| Method | URL                                      | Who can access          |
|--------|------------------------------------------|-------------------------|
| GET    | /api/public/info                         | Everyone                |
| POST   | /api/auth/register                       | Everyone                |
| GET    | /api/employee/me                         | EMPLOYEE, ADMIN         |
| GET    | /api/admin/employees                     | ADMIN                   |
| PATCH  | /api/admin/employees/{username}/status   | ADMIN                   |

## Register payload
POST http://localhost:8080/api/auth/register  (Body > raw > JSON)
{
  "fullName": "Priya Sharma",
  "username": "priya",
  "password": "Priya@123",
  "email": "priya@company.com",
  "department": "HR"
}

## Unlock a locked account (login as admin)
PATCH http://localhost:8080/api/admin/employees/mike/status
{
  "accountLocked": false
}
