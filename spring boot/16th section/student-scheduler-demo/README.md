# 16.1 Scheduled Processing - Daily Student Report

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_scheduler_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Watch the console - the jobs run by themselves:
   - [FIXED RATE]  every 30 seconds
   - [CRON]        every minute (demo). Daily 8 AM = app.report.cron=0 0 8 * * *
   - [FIXED DELAY] 60 seconds after the previous cleanup finished

## Endpoints (Postman)

### 1. Add students (so the report has data)
POST http://localhost:8080/students/bulk
Content-Type: application/json

[
  { "name": "Ravi Kumar", "email": "ravi@example.com",  "course": "Java Full Stack", "marks": 85 },
  { "name": "Sita Devi",  "email": "sita@example.com",  "course": "Java Full Stack", "marks": 92 },
  { "name": "Arjun Rao",  "email": "arjun@example.com", "course": "Data Science",    "marks": 74 }
]

POST http://localhost:8080/students
{ "name": "Kiran Reddy", "email": "kiran@example.com", "course": "Spring Boot", "marks": 79 }

### 2. List students
GET http://localhost:8080/students

### 3. See the reports created by the scheduler
GET http://localhost:8080/reports
GET http://localhost:8080/reports/latest

### 4. Run the report job right now (generatedBy = MANUAL)
POST http://localhost:8080/reports/run

## Experiment
1. Start the app and wait one minute - the [CRON] job creates today's report.
2. Add more students, wait another minute, call GET /reports/latest:
   totals changed and generatedBy = SCHEDULER.
3. Change app.report.cron to  */10 * * * * *  (every 10 seconds), restart, watch the console.
