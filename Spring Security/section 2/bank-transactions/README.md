# Bank Transaction Management System - Method-Level Security

Run: database bank_db is auto-created. Start with `mvn spring-boot:run`

Use Postman > Authorization > Basic Auth.
Accounts: customer1/cust123, customer2/cust456, teller1/teller123, manager1/manager123
Demo bank accounts: ACC1001 (customer1), ACC1002 (customer2)

POST   http://localhost:8080/api/accounts                      (MANAGER)
  {"accountNumber":"ACC1003","holderUsername":"customer1","balance":1000.00}
GET    http://localhost:8080/api/accounts                      (MANAGER, @Secured)
GET    http://localhost:8080/api/accounts/ACC1001              (owner, TELLER, MANAGER, @PostAuthorize)
POST   http://localhost:8080/api/accounts/ACC1001/deposit      (TELLER, MANAGER)
  {"amount": 500.00}
POST   http://localhost:8080/api/accounts/ACC1001/withdraw     (TELLER, MANAGER)
  {"amount": 200.00}
DELETE http://localhost:8080/api/accounts/ACC1002              (MANAGER)
