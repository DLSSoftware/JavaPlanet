# Multi-Model AI Chat Application (Spring AI)

## Setup
1. MySQL:  CREATE DATABASE multimodel_db;
2. Edit username/password in src/main/resources/application.properties
3. Set the keys of the providers you want to use (others can stay unset):
     OPENAI_API_KEY, ANTHROPIC_API_KEY, GEMINI_API_KEY
   Ollama (local, no key):  ollama pull llama3.2   (Ollama must be running on port 11434)
4. Run:  mvn spring-boot:run      (server: http://localhost:8080)

## Endpoints (Postman)
GET  http://localhost:8080/api/chat/providers
POST http://localhost:8080/api/chat/openai    {"message":"Explain Spring AI in two lines"}
POST http://localhost:8080/api/chat/claude    {"message":"Explain Spring AI in two lines"}
POST http://localhost:8080/api/chat/gemini    {"message":"Explain Spring AI in two lines"}
POST http://localhost:8080/api/chat/ollama    {"message":"Explain Spring AI in two lines"}
POST http://localhost:8080/api/chat/compare   {"message":"Give 3 tips to learn Java faster"}
GET  http://localhost:8080/api/chat/logs
GET  http://localhost:8080/api/chat/logs/claude
