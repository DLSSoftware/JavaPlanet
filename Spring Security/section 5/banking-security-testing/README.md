# Automated Security Testing for Banking APIs

Run tests (no MySQL needed):   mvn test
Run application (MySQL needed): mvn spring-boot:run   (http://localhost:8080)

Users (HTTP Basic):  manager / manager123 (ROLE_MANAGER)   customer / customer123 (ROLE_CUSTOMER)

| Method | URL                                   | Who                 | CSRF header |
|--------|---------------------------------------|---------------------|-------------|
| GET    | /api/csrf                             | anyone              | no          |
| GET    | /api/accounts                         | MANAGER             | no          |
| GET    | /api/accounts/{id}                    | CUSTOMER, MANAGER   | no          |
| POST   | /api/accounts                         | MANAGER             | yes         |
| POST   | /api/accounts/{id}/deposit            | CUSTOMER, MANAGER   | yes         |
| DELETE | /api/accounts/{id}                    | MANAGER             | yes         |

POST /api/accounts            {"accountNumber":"ACC1001","holderName":"Ravi Kumar","balance":5000}
POST /api/accounts/1/deposit  {"amount":1500}
