# Multi-Branch Employee Login System - Custom Authentication Provider

Run: database branch_db is auto-created. Start with `mvn spring-boot:run`

Branches: HYD (5 attempts), BLR (3 attempts), CHN (inactive)
Employees (username / password / branch):
  emp101 / emp123 / HYD (EMPLOYEE)     mgr101 / mgr123 / HYD (MANAGER)
  emp201 / emp456 / BLR (EMPLOYEE)     mgr201 / mgr456 / BLR (MANAGER)
  emp301 / emp789 / CHN (EMPLOYEE, branch inactive)

POST http://localhost:8080/api/login   (JSON, creates a session cookie; Postman keeps it)
  {"username":"emp101","password":"emp123","branchCode":"HYD"}
GET  http://localhost:8080/api/employees/me          (any logged-in employee)
GET  http://localhost:8080/api/employees/branch      (MANAGER)
GET  http://localhost:8080/api/branches              (MANAGER)
POST http://localhost:8080/api/employees/emp201/unlock   (MANAGER of the same branch)
POST http://localhost:8080/api/logout
