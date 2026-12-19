# AI-Based Resume Information Extractor (Spring AI Structured Output + MySQL)

## Setup
1. MySQL: CREATE DATABASE resume_extractor;
2. Update username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run: mvn spring-boot:run   (port 8080)

## Endpoints (Postman)
POST http://localhost:8080/api/resumes/extract     -> structured object, saved to MySQL
POST http://localhost:8080/api/resumes/skills      -> List<String>
POST http://localhost:8080/api/resumes/summary     -> Map (headline, strengths, suitableRoles)
  Body for all three:
  {
    "resumeText": "Rahul Sharma | rahul.sharma@example.com | +91 98765 43210. Senior Java Developer with 6 years of experience. Skills: Java, Spring Boot, Hibernate, MySQL, Docker, AWS. Education: B.Tech in Computer Science, JNTU (2016); Oracle Certified Java Professional."
  }

GET  http://localhost:8080/api/resumes
GET  http://localhost:8080/api/resumes/1
GET  http://localhost:8080/api/resumes/search?skill=docker
