# 17.1 Transaction Basics, Commit and Rollback - Bank Transfer

## Setup
1. Create the database in MySQL:  `CREATE DATABASE bank_transfer_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Watch the console: SQL statements, and "Getting transaction" / "Completing transaction" lines.

## Step 0 - create two accounts (total money = 15000)
POST http://localhost:8080/accounts
{ "accountNumber": "ACC1001", "holderName": "Ravi Kumar", "balance": 10000 }

POST http://localhost:8080/accounts
{ "accountNumber": "ACC1002", "holderName": "Sita Devi", "balance": 5000 }

GET http://localhost:8080/accounts/balances

## Transfer body (same for all transfer URLs)
{
  "fromAccount": "ACC1001",
  "toAccount": "ACC1002",
  "amount": 2000,
  "failureMode": "NONE"
}
failureMode:  NONE | AFTER_DEBIT_RUNTIME | AFTER_DEBIT_CHECKED

## Experiment (run in this order)

| # | URL                                    | amount | failureMode          | Result                                  | ACC1001 | ACC1002 | TOTAL |
|---|----------------------------------------|--------|----------------------|-----------------------------------------|---------|---------|-------|
| 1 | POST /transfers                        | 2000   | NONE                 | COMMIT                                  | 8000    | 7000    | 15000 |
| 2 | POST /transfers                        | 1000   | AFTER_DEBIT_RUNTIME  | ROLLBACK (runtime exception)            | 8000    | 7000    | 15000 |
| 3 | POST /transfers                        | 1000   | AFTER_DEBIT_CHECKED  | ROLLBACK (rollbackFor = Exception)      | 8000    | 7000    | 15000 |
| 4 | POST /transfers                        | 99999  | NONE                 | ROLLBACK (insufficient funds)           | 8000    | 7000    | 15000 |
| 5 | POST /transfers/default-rollback-rules | 1000   | AFTER_DEBIT_CHECKED  | COMMITS the debit! (checked exception)  | 7000    | 7000    | 14000 |
| 6 | POST /transfers/without-transaction    | 500    | AFTER_DEBIT_RUNTIME  | No rollback - money lost                | 6500    | 7000    | 13500 |
| 7 | POST /transfers/with-limit             | 3500   | NONE                 | setRollbackOnly (limit is 3000)         | 6500    | 7000    | 13500 |

Rows 5 and 6 show the problems. The TOTAL is no longer 15000 - money disappeared.

Other URLs:
GET http://localhost:8080/accounts
GET http://localhost:8080/accounts/ACC1001
GET http://localhost:8080/accounts/balances
GET http://localhost:8080/transfers          (history - rolled back transfers have NO row)

To start over: drop and create the database again, or create new accounts with new numbers.
