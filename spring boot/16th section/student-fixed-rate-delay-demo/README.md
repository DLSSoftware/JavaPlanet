# 16.2 Fixed-rate and Fixed-delay Execution

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_periodic_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Watch the console. Four tasks start 5 seconds after startup:

   | Task                       | Style       | Timing                                   |
   |----------------------------|-------------|------------------------------------------|
   | Application status check   | fixed rate  | every 10 s (start to start)              |
   | Student report             | fixed delay | 15 s after the previous run FINISHED     |
   | Demo A (work 2 s)          | fixed rate  | every 5 s  -> gap between starts = 5000  |
   | Demo B (work 2 s)          | fixed delay | 5 s after finish -> gap = 7000 ms        |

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

### 3. Task results
GET http://localhost:8080/tasks/stats          (runs + gap between the last two starts)
GET http://localhost:8080/tasks/status-logs    (saved by the fixed-rate task)
GET http://localhost:8080/tasks/report-logs    (saved by the fixed-delay task)

### 4. Pause / resume all tasks
POST http://localhost:8080/tasks/pause
POST http://localhost:8080/tasks/resume

## Experiment: make the work LONGER than the period
Set  app.task.demo-work-ms=8000  and restart.
- Demo A (fixed rate)  : gap = about 8000 ms  - runs back-to-back, never overlap
- Demo B (fixed delay) : gap = about 13000 ms - 8000 work + 5000 delay
