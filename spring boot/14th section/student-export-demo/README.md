# 14.1 CSV Export and Excel Export - Student Reports

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_export_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)

## Endpoints

### 1. Add sample students (Postman)
POST http://localhost:8080/students/bulk
Content-Type: application/json

[
  { "name": "Ravi Kumar",  "email": "ravi@example.com",  "course": "Java Full Stack", "department": "CSE",  "marks": 85, "admissionDate": "2026-06-15" },
  { "name": "Sita Devi",   "email": "sita@example.com",  "course": "Java Full Stack", "department": "CSE",  "marks": 92, "admissionDate": "2026-06-16" },
  { "name": "Arjun Rao",   "email": "arjun@example.com", "course": "Data Science",    "department": "IT",   "marks": 74, "admissionDate": "2026-07-01" },
  { "name": "Meena, K",    "email": "meena@example.com", "course": "Data Science",    "department": "IT",   "marks": 68, "admissionDate": "2026-07-03" }
]

(The name "Meena, K" has a comma on purpose - the CSV export quotes it correctly.)

### 2. Add one student
POST http://localhost:8080/students
{
  "name": "Kiran Reddy",
  "email": "kiran@example.com",
  "course": "Spring Boot",
  "department": "ECE",
  "marks": 79,
  "admissionDate": "2026-08-10"
}

### 3. List students
GET http://localhost:8080/students

### 4. Download CSV (open in the browser, or Postman > Send and Download)
GET http://localhost:8080/students/export/csv
GET http://localhost:8080/students/export/csv?course=Data Science

### 5. Download Excel
GET http://localhost:8080/students/export/excel
GET http://localhost:8080/students/export/excel?course=Java Full Stack

Open the .xlsx in Excel: styled header, frozen header row, filter buttons,
formatted dates, and a Total / Average row calculated by formulas.
