# Enterprise User and Permission Management System

Run: mvn spring-boot:run   (MySQL must be running; database `enterprisedb` is created automatically)
Edit the MySQL username/password in src/main/resources/application.properties.

Seeded users (Postman -> Authorization -> Basic Auth):
  admin    / admin123     ROLE ADMIN    (all permissions)
  manager  / manager123   ROLE MANAGER  (USER_READ, USER_UPDATE, REPORT_VIEW)
  employee / employee123  ROLE EMPLOYEE (REPORT_VIEW)

| Method | URL                              | Needs permission |
|--------|----------------------------------|------------------|
| GET    | /api/me                          | any logged-in    |
| GET    | /api/users                       | USER_READ        |
| GET    | /api/users/{id}                  | USER_READ        |
| POST   | /api/users                       | USER_CREATE      |
| PUT    | /api/users/{id}/roles            | USER_UPDATE      |
| PATCH  | /api/users/{id}/status?enabled=  | USER_UPDATE      |
| DELETE | /api/users/{id}                  | USER_DELETE      |
| GET    | /api/roles                       | ROLE_MANAGE      |
| POST   | /api/roles                       | ROLE_MANAGE      |
| GET    | /api/permissions                 | ROLE_MANAGE      |
| POST   | /api/permissions                 | ROLE_MANAGE      |
| PUT    | /api/roles/{roleName}/permissions| ROLE_MANAGE      |
| GET    | /api/reports                     | REPORT_VIEW      |

POST /api/users                        {"username":"john","password":"john123","fullName":"John Doe"}
PUT  /api/users/4/roles                ["MANAGER"]
POST /api/roles                        {"name":"AUDITOR"}
POST /api/permissions                  {"name":"REPORT_EXPORT"}
PUT  /api/roles/AUDITOR/permissions    ["USER_READ","REPORT_VIEW","REPORT_EXPORT"]
