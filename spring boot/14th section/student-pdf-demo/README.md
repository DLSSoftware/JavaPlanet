# 14.3 PDF Export - Student Academic Report

## Setup
1. Create the database in MySQL:  `CREATE DATABASE student_pdf_db;`
2. Edit `src/main/resources/application.properties` (MySQL username / password, college name)
3. Run: `mvn spring-boot:run`  (server: http://localhost:8080)

## Endpoints

### 1. Create a student with subject marks (Postman)
POST http://localhost:8080/students
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "course": "B.Tech",
  "department": "Computer Science",
  "admissionDate": "2024-06-15",
  "marks": [
    { "subjectName": "Java Programming",     "marks": 88 },
    { "subjectName": "Database Systems",     "marks": 76 },
    { "subjectName": "Data Structures",      "marks": 91 },
    { "subjectName": "Operating Systems",    "marks": 67 },
    { "subjectName": "Computer Networks",    "marks": 72 },
    { "subjectName": "Mathematics",          "marks": 95, "maxMarks": 100 }
  ]
}

### 2. A student with a failed subject (result becomes FAIL)
POST http://localhost:8080/students
{
  "name": "Arjun Rao",
  "email": "arjun@example.com",
  "course": "B.Tech",
  "department": "Information Technology",
  "admissionDate": "2024-06-15",
  "marks": [
    { "subjectName": "Java Programming", "marks": 55 },
    { "subjectName": "Mathematics",      "marks": 32 },
    { "subjectName": "Physics",          "marks": 61 }
  ]
}

### 3. List / get students
GET http://localhost:8080/students
GET http://localhost:8080/students/1

### 4. Download the PDF report
GET http://localhost:8080/students/1/report/pdf

### 5. Open the PDF inside the browser tab
GET http://localhost:8080/students/1/report/pdf?inline=true
