# LDAP Authentication and Authorization - Enterprise Employee Directory System

Spring Boot 3.3.5 | Java 17 or newer | Maven | MySQL 8.x | port 8080 | no Lombok

An embedded LDAP server (UnboundID, port 8389) acts as the organizational directory. It is loaded from
src/main/resources/company.ldif. Nothing else has to be installed except MySQL.

## Run
1. Start MySQL (user root / password root, change in application.properties if different). Database enterprise_directory is created automatically.
2. mvn spring-boot:run   (or run LdapDirectoryApplication in IntelliJ)

## LDAP accounts (password is checked by LDAP, not by the application)
| Username | Password | LDAP groups -> roles | Department |
|---|---|---|---|
| rahul  | rahul123  | EMPLOYEE | Engineering |
| priya  | priya123  | EMPLOYEE, MANAGER | Engineering |
| anita  | anita123  | EMPLOYEE, HR_ADMIN | Human Resources |
| vikram | vikram123 | EMPLOYEE | Finance |

## URLs (Postman: Authorization tab -> Basic Auth)
| Method | URL | Allowed roles |
|---|---|---|
| GET | http://localhost:8080/api/me | EMPLOYEE |
| GET | http://localhost:8080/api/employees?department=Engineering | EMPLOYEE |
| GET | http://localhost:8080/api/directory/search?name=ra | EMPLOYEE |
| GET | http://localhost:8080/api/manager/employees | MANAGER, HR_ADMIN |
| POST | http://localhost:8080/api/hr/employees | HR_ADMIN |
| GET | http://localhost:8080/api/hr/access-logs | HR_ADMIN |

## POST payload (login as anita / anita123)
POST http://localhost:8080/api/hr/employees
{"empId":"suman","fullName":"Suman Reddy","email":"suman.reddy@company.com","department":"Engineering","designation":"QA Engineer","phoneNumber":"+91-9000000005","location":"Hyderabad"}

## Expected results
- rahul  GET /api/manager/employees -> 403
- priya  GET /api/manager/employees -> Engineering employees (department taken from her LDAP entry)
- priya  POST /api/hr/employees     -> 403
- anita  POST /api/hr/employees     -> 201
- wrong password                    -> 401

## Using a real directory instead of the embedded one
Change app.ldap.url (and the DN pattern / group base) in application.properties and delete the spring.ldap.embedded.* lines.
