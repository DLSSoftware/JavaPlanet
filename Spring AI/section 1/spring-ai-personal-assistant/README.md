# AI-Powered Personal Assistant using Spring AI

## Setup
1. MySQL:  CREATE DATABASE assistant_db;
2. Edit username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run:  mvn spring-boot:run      (server: http://localhost:8080)

## Endpoints (Postman)
POST http://localhost:8080/api/tasks
     {"title":"Submit project report","dueDate":"2026-11-28","priority":"HIGH"}
POST http://localhost:8080/api/tasks
     {"title":"Buy groceries","dueDate":"2026-11-27","priority":"LOW"}
GET  http://localhost:8080/api/tasks
PUT  http://localhost:8080/api/tasks/1/complete
POST http://localhost:8080/api/assistant/chat
     {"sessionId":"rj-1","message":"Hi, my name is RJ. Suggest a 3-step morning routine."}
POST http://localhost:8080/api/assistant/chat
     {"sessionId":"rj-1","message":"What is my name?"}
GET  http://localhost:8080/api/assistant/history/rj-1
GET  http://localhost:8080/api/assistant/plan
