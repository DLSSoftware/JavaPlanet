# 16.3 Cron-based Scheduling - Student Reports at a Specific Time

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_cron_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)

## Cron format (Spring uses 6 fields)
    second  minute  hour  day-of-month  month  day-of-week
    0..59   0..59   0..23   1..31       1..12  0..7 or SUN..SAT

    *      every value            */15   every 15 units
    1,15   list                   9-17   range
    L      last day of the month  MON-FRI  weekday range

    0 30 8 * * *           every day at 8:30:00 AM
    0 0 9 * * MON          every Monday at 9:00 AM
    0 0 9-17 * * MON-FRI   every hour on the hour, 9 AM to 5 PM, Mon-Fri
    0 0 18 L * *           last day of every month at 6:00 PM
    */20 * * * * *         every 20 seconds (testing)
    -                      job disabled

## Endpoints (Postman)

### 1. Add students
POST http://localhost:8080/students/bulk
Content-Type: application/json

[
  { "name": "Ravi Kumar", "email": "ravi@example.com",  "course": "Java Full Stack", "marks": 85 },
  { "name": "Sita Devi",  "email": "sita@example.com",  "course": "Java Full Stack", "marks": 92 },
  { "name": "Arjun Rao",  "email": "arjun@example.com", "course": "Data Science",    "marks": 74 }
]

POST http://localhost:8080/students
{ "name": "Kiran Reddy", "email": "kiran@example.com", "course": "Spring Boot", "marks": 79 }

GET  http://localhost:8080/students

### 2. See the configured jobs and when they run next
GET http://localhost:8080/schedule/jobs

### 3. Preview ANY cron expression (before using it)
GET http://localhost:8080/schedule/preview?cron=0 30 8 * * *&count=5
GET http://localhost:8080/schedule/preview?cron=0 0 18 L * *&count=3&zone=Asia/Kolkata
GET http://localhost:8080/schedule/preview?cron=0 0 25 * * *        (invalid -> 400 error)

### 4. Reports saved by the cron jobs
GET http://localhost:8080/reports
GET http://localhost:8080/reports?type=DAILY

### 5. Run a report now (triggeredBy = MANUAL)
POST http://localhost:8080/reports/run/DAILY
POST http://localhost:8080/reports/run/WEEKLY
POST http://localhost:8080/reports/run/MONTHLY
POST http://localhost:8080/reports/run/OFFICE_HOURS

## Experiment
A. Daily at a specific time: the default app.cron.daily=0 30 8 * * *  ->  every day at 8:30 AM IST.
   Check the next runs with GET /schedule/jobs.
B. See it fire without waiting a day: set  app.cron.daily=*/20 * * * * *  and restart.
   Watch the console and call GET /reports?type=DAILY (triggeredBy = CRON).
C. Run it at the next minute: if it is 14:07 now, use  app.cron.daily=0 8 14 * * *
D. Disable a job: app.cron.weekly=-  and check GET /schedule/jobs (status = DISABLED).
