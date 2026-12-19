# Conversation Memory and Session Management in Spring AI
Use case: Personalized AI Learning Assistant

## Run
1. Start MySQL 8.x (user root / password root, or change application.properties)
2. Set your key:  export OPENAI_API_KEY=sk-...      (Windows: setx OPENAI_API_KEY "sk-...")
3. mvn spring-boot:run      (http://localhost:8080)

## Endpoints (use Postman)
1. POST   /api/learners                     {"name":"Ravi","level":"BEGINNER","goal":"Become a Spring Boot developer","preferredStyle":"short explanations with examples"}
2. POST   /api/sessions                     {"learnerId":1,"title":"Learning Spring Boot Basics"}
3. POST   /api/sessions/{sessionId}/chat    {"message":"What is dependency injection?"}
4. POST   /api/sessions/{sessionId}/chat    {"message":"Give me one more example of what you just explained"}
5. GET    /api/sessions/{sessionId}/history
6. GET    /api/learners/1/sessions
7. PUT    /api/sessions/{sessionId}/close
8. DELETE /api/sessions/{sessionId}/memory
