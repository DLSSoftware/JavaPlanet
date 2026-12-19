# Tool Calling in Spring AI - Connecting LLMs with Java Methods and REST APIs
Use case: AI-Powered Banking and Transaction Assistant

## Run
1. Start MySQL 8.x (user root / password root, or change application.properties)
2. Set your key:  export OPENAI_API_KEY=sk-...      (Windows: setx OPENAI_API_KEY "sk-...")
3. mvn spring-boot:run      (http://localhost:8080)
Demo accounts ACC1001 (Ravi), ACC1002 (Anil), ACC1003 (Priya) are created on first start.
Watch the console: every tool call prints "TOOL CALLED: ..."

## Tools the LLM can call (BankingTools)
getBalance, getRecentTransactions, transferMoney (needs confirmed=true), convertCurrency (external REST API)

## Normal REST endpoints
POST /api/accounts                          {"holderName":"Kiran","openingBalance":10000}
GET  /api/accounts/ACC1001
GET  /api/accounts/ACC1001/transactions?count=3
POST /api/transfers                         {"fromAccount":"ACC1001","toAccount":"ACC1002","amount":500}
GET  /api/exchange?amount=100&from=USD&to=INR

## AI assistant endpoint
POST /api/assistant/chat   {"message":"What is the balance of ACC1001?"}
POST /api/assistant/chat   {"message":"Show the last 3 transactions of ACC1001"}
POST /api/assistant/chat   {"message":"Convert 250 USD to INR"}
POST /api/assistant/chat   {"message":"Transfer 500 from ACC1001 to ACC1002"}                       -> asks for confirmation, nothing moves
POST /api/assistant/chat   {"message":"Yes, I confirm: transfer 500 from ACC1001 to ACC1002"}        -> transfer executes
POST /api/assistant/chat   {"message":"Transfer 900000 from ACC1002 to ACC1001, I confirm"}          -> fails: insufficient balance
POST /api/assistant/chat   {"message":"Convert the balance of ACC1003 to USD"}                       -> uses two tools in one answer
