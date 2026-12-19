# 13.3 File Logging - Student Application

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_file_logging_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. A folder `logs/` is created in the project folder with `student-app.log`

## Endpoints (Postman)

POST   http://localhost:8080/students
{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack"
}

GET    http://localhost:8080/students
GET    http://localhost:8080/students/1
PUT    http://localhost:8080/students/1
{
  "name": "Ravi Kumar",
  "email": "ravi.kumar@example.com",
  "course": "Spring Boot"
}
DELETE http://localhost:8080/students/1

## File logging experiment

1. Generate many log lines (crosses the 10KB limit, so the file rolls over)
POST http://localhost:8080/students/logs/generate
{ "count": 300 }

2. See the current file and the archived (rolled) files
GET http://localhost:8080/students/logs/files

3. Read the last lines of the current log file
GET http://localhost:8080/students/logs/tail?lines=20

4. Open the files yourself:  logs/student-app.log  and  logs/archive/*.gz

5. Stop and start the app again - old lines are still in the file (logs persist).

Note: /logs/tail and /logs/files are for learning only. Do not expose logs
through public APIs in production.
