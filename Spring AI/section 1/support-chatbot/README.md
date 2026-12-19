# Smart Customer Support Chatbot (Spring AI: ChatModel and ChatClient)

## Setup
1. MySQL:  CREATE DATABASE support_db;
2. Edit username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run:  mvn spring-boot:run      (server: http://localhost:8080)

## Endpoints (Postman)
POST http://localhost:8080/api/support/chatmodel
     {"message":"Where is my order #1234? It was due yesterday."}
POST http://localhost:8080/api/support/chatclient
     {"customerName":"Ravi","message":"How can I return a damaged product?"}
POST http://localhost:8080/api/support/tickets
     {"customerName":"Ravi","message":"I was charged twice for my order and nobody is replying. This is very frustrating!"}
POST http://localhost:8080/api/support/tickets
     {"customerName":"Anita","message":"Please tell me how to change my delivery address."}
GET  http://localhost:8080/api/support/tickets
GET  http://localhost:8080/api/support/tickets/1
GET  http://localhost:8080/api/support/tickets/priority/HIGH
