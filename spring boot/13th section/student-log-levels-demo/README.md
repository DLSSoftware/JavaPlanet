# 13.2 Log Levels - Student Processing

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_log_levels_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)
4. Watch the console and `logs/student-levels.log`

## Endpoints (Postman)

### 1. Register  -> INFO (success)
POST http://localhost:8080/students/register
{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "Java Full Stack",
  "age": 21
}

### 2. Register with age 12 -> WARN (rejected)
POST http://localhost:8080/students/register
{
  "name": "Kid",
  "email": "kid@example.com",
  "course": "Java",
  "age": 12
}

### 3. Register same email again -> WARN (duplicate)

### 4. Process result BEFORE marks are set -> ERROR (missing data)
POST http://localhost:8080/students/1/process-result

### 5. Set marks, then process
PUT http://localhost:8080/students/1/marks
{ "marks": 82 }

POST http://localhost:8080/students/1/process-result      -> INFO DISTINCTION
(marks 55 -> INFO PASSED,  marks 30 -> WARN FAILED)

### 6. Student not found -> WARN
POST http://localhost:8080/students/999/process-result

### 7. See all five levels at once
GET http://localhost:8080/students/log-demo

### 8. List students
GET http://localhost:8080/students

## Experiment
Change `logging.level.com.example.loglevels.service` to INFO, restart, and call
/students/log-demo again - TRACE and DEBUG lines disappear.
