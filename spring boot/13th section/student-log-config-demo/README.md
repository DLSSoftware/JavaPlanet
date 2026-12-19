# 13.4 Log Configuration - Rolling Logs with Logback

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_log_config_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Folder `logs/` is created with `student-app.log` and `student-error.log`

Logging is configured in `src/main/resources/logback-spring.xml`
(format, destinations, rolling policy, levels per profile).

## Endpoints (Postman)

POST   http://localhost:8080/students
{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack"
}
GET    http://localhost:8080/students
GET    http://localhost:8080/students/1

## Experiment

1. Generate many lines (crosses 10KB, so the file rolls into logs/archive/*.gz)
POST http://localhost:8080/students/logs/generate
{ "count": 300 }

2. Write an ERROR with stack trace (goes to student-error.log as well)
POST http://localhost:8080/students/logs/simulate-error

3. List current and archived files
GET http://localhost:8080/students/logs/files

4. Read the last lines
GET http://localhost:8080/students/logs/tail?type=app&lines=20
GET http://localhost:8080/students/logs/tail?type=error&lines=20

5. Change a level at runtime (no restart)
POST http://localhost:8080/students/logs/level
{ "logger": "com.example.logconfig", "level": "WARN" }
Then call GET /students - the INFO lines no longer appear.
Set it back with { "logger": "com.example.logconfig", "level": "DEBUG" }

6. Switch to the prod profile (console off, root level WARN)
mvn spring-boot:run -Dspring-boot.run.profiles=prod

Note: the /logs/* endpoints are for learning only. Do not expose logs or
level-changing APIs publicly in production.
