# AI Financial Approval and Audit Workflow System
Spring AI human-in-the-loop (HITL) tool approval + Spring Boot + MySQL

How it works
1. The user asks the AI in plain English ("Pay invoice INV-101").
2. The AI chooses a tool. Spring AI internal tool execution is switched OFF, so the AI can only PROPOSE the tool call.
3. Safe tools (getAccountBalance, getInvoiceStatus) run automatically.
4. Sensitive tools (payVendorInvoice, transferFunds) are NOT run. The proposed call is saved as a PENDING approval request.
5. A human approves or rejects. Only after APPROVE does the system run the tool.
6. Every step is written to the audit_log table.

Approval rules
- Amount below 100000  -> a MANAGER or DIRECTOR can approve.
- Amount 100000 or more -> only a DIRECTOR can approve.
- The person who made the request can never approve it (separation of duties).

## Run
1. Install JDK 17, Maven 3.9+, MySQL 8.x.
2. Edit spring.datasource.password in src/main/resources/application.properties.
3. Set your key:
   - Windows (cmd): set OPENAI_API_KEY=sk-...
   - Linux/Mac:     export OPENAI_API_KEY=sk-...
4. mvn clean spring-boot:run
5. Open http://localhost:8080/  (simple approval page)

The database finance_workflow_db is created automatically.
Sample data: Operating Account 500000, Payroll Account 200000, Reserve Account 1000000;
invoices INV-101 (25000), INV-102 (150000), INV-103 (8000).

## Where to run what
- Browser: every GET url and the home page.
- Postman: every POST url (Body > raw > JSON).

## Endpoints
POST http://localhost:8080/api/workflow/requests
     {"request": "What is the balance of the Operating Account?", "requestedBy": "alice"}      (safe tool, runs automatically)
     {"request": "Pay invoice INV-101", "requestedBy": "alice"}                              (needs a MANAGER)
     {"request": "Pay invoice INV-102", "requestedBy": "alice"}                              (150000, needs a DIRECTOR)
     {"request": "Transfer 30000 from Reserve Account to Payroll Account", "requestedBy": "alice"}

GET  http://localhost:8080/api/workflow/approvals
GET  http://localhost:8080/api/workflow/approvals?status=PENDING
GET  http://localhost:8080/api/workflow/approvals/1

POST http://localhost:8080/api/workflow/approvals/1/decision
     {"decision": "APPROVE", "approver": "bob", "role": "MANAGER", "comment": "Invoice verified"}
     {"decision": "REJECT",  "approver": "bob", "role": "MANAGER", "comment": "Amount does not match the purchase order"}
     {"decision": "APPROVE", "approver": "carol", "role": "DIRECTOR", "comment": "Approved for payment"}

GET  http://localhost:8080/api/workflow/approvals/1/audit      (audit trail of one request)
GET  http://localhost:8080/api/workflow/audit                  (latest 50 events)
GET  http://localhost:8080/api/finance/accounts
GET  http://localhost:8080/api/finance/invoices
GET  http://localhost:8080/actuator/health

## Things to try
- Approve as "alice" (the requester)           -> 403, separation of duties
- Approve INV-102 as a MANAGER                 -> 403, needs a DIRECTOR
- Approve the same request twice               -> 409, already decided
- Reject a request, then check the invoice     -> it stays UNPAID
