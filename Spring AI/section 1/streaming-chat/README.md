# Real-Time AI Chat Application (Spring AI Streaming + MySQL)

## Setup
1. MySQL: CREATE DATABASE streaming_chat;
2. Update username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run: mvn spring-boot:run   (port 8080)

## Browser (streaming demo page)
http://localhost:8080/index.html

## Endpoints (Postman)
POST http://localhost:8080/api/chat/sessions
  {"title": "My first chat"}

GET  http://localhost:8080/api/chat/sessions

POST http://localhost:8080/api/chat/sessions/1/ask        (normal, full answer at once)
  {"message": "Explain Spring Boot in 5 lines"}

POST http://localhost:8080/api/chat/sessions/1/stream     (streaming, tokens arrive live)
  {"message": "Write a short story about a robot"}

GET  http://localhost:8080/api/chat/sessions/1/messages

curl test for streaming (-N turns off buffering):
curl -N -X POST http://localhost:8080/api/chat/sessions/1/stream -H "Content-Type: application/json" -d '{"message":"Count from 1 to 10 slowly"}'
