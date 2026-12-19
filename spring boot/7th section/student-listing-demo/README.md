# student-listing-demo  (7.4 Combined Search, Sorting and Pagination)

Spring Boot 3.2.5 + Spring Data JPA + MySQL (Java 17)

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_listing_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082`

## The one listing endpoint
`GET /students`

| Parameter | Meaning | Default |
|-----------|---------|---------|
| `keyword` | Searches name, email and department (partial, ignores case) | none (all students) |
| `department` | Exact department filter (ignores case) | none |
| `page` | Page number, starts at 0 | 0 |
| `size` | Records per page (maximum 50) | 5 |
| `sort` | `field,direction`; repeat for several fields | `id,asc` |

Sortable fields: `id`, `name`, `email`, `department`, `age`, `registrationDate`
Invalid sort field returns `400` with an error message.

---

## 1. POST endpoints (insert data first)

### POST http://localhost:8082/students/bulk
Content-Type: application/json
```json
[
  {"name": "Arun Kumar",   "email": "arun.kumar@gmail.com",  "department": "CSE",   "age": 20, "registrationDate": "2024-06-15"},
  {"name": "Bhavya Sri",   "email": "bhavya@outlook.com",    "department": "CSE",   "age": 22, "registrationDate": "2023-08-01"},
  {"name": "Charan Teja",  "email": "charan.teja@gmail.com", "department": "ECE",   "age": 19, "registrationDate": "2025-01-10"},
  {"name": "Divya Rani",   "email": "divya@college.edu",     "department": "ECE",   "age": 21, "registrationDate": "2024-02-20"},
  {"name": "Esha Reddy",   "email": "esha.reddy@gmail.com",  "department": "CSE",   "age": 23, "registrationDate": "2022-11-05"},
  {"name": "Farhan Ali",   "email": "farhan@college.edu",    "department": "MECH",  "age": 20, "registrationDate": "2024-09-12"},
  {"name": "Gayatri Devi", "email": "gayatri@outlook.com",   "department": "CIVIL", "age": 22, "registrationDate": "2025-03-03"},
  {"name": "Harsha Vardhan","email": "harsha@gmail.com",     "department": "ECE",   "age": 24, "registrationDate": "2021-07-25"},
  {"name": "Indu Priya",   "email": "indu@gmail.com",        "department": "CSE",   "age": 21, "registrationDate": "2024-04-18"},
  {"name": "Jaya Lakshmi", "email": "jaya@college.edu",      "department": "CSE",   "age": 20, "registrationDate": "2025-05-30"},
  {"name": "Kiran Kumar",  "email": "kiran@gmail.com",       "department": "ECE",   "age": 25, "registrationDate": "2020-06-14"},
  {"name": "Lavanya Rao",  "email": "lavanya@outlook.com",   "department": "CSE",   "age": 19, "registrationDate": "2025-08-09"},
  {"name": "Manoj Reddy",  "email": "manoj@gmail.com",       "department": "MECH",  "age": 23, "registrationDate": "2023-01-22"},
  {"name": "Nandini Sri",  "email": "nandini@college.edu",   "department": "CSE",   "age": 22, "registrationDate": "2022-03-17"}
]
```

### POST http://localhost:8082/students
Content-Type: application/json
```json
{"name": "Omkar Naidu", "email": "omkar@gmail.com", "department": "CSE", "age": 21, "registrationDate": "2024-10-01"}
```
If `registrationDate` is left out, today's date is saved.

---

## 2. GET endpoints

| # | Purpose | URL |
|---|---------|-----|
| 1 | Default listing (page 0, 5 per page, by id) | `GET /students` |
| 2 | Pagination only: page 2, 4 per page | `GET /students?page=1&size=4` |
| 3 | Sorting only: name A-Z | `GET /students?sort=name,asc` |
| 4 | Sorting only: youngest first | `GET /students?sort=age,asc` |
| 5 | Sorting only: newest registration first | `GET /students?sort=registrationDate,desc` |
| 6 | Search only: keyword "kumar" | `GET /students?keyword=kumar` |
| 7 | Search only: keyword "gmail" (matches email) | `GET /students?keyword=gmail` |
| 8 | Department filter: ECE | `GET /students?department=ECE` |
| 9 | Search + Pagination | `GET /students?keyword=gmail&page=0&size=3` |
| 10 | Search + Sorting | `GET /students?keyword=gmail&sort=name,asc` |
| 11 | Sorting + Pagination | `GET /students?sort=age,desc&page=1&size=5` |
| 12 | ALL THREE: search + sort + page | `GET /students?keyword=gmail&sort=age,desc&page=0&size=3` |
| 13 | ALL THREE + department filter | `GET /students?keyword=a&department=CSE&sort=registrationDate,desc&page=0&size=4` |
| 14 | Multi-field sort: department A-Z, then age high to low | `GET /students?sort=department,asc&sort=age,desc&size=6` |
| 15 | Invalid sort field (returns 400) | `GET /students?sort=salary,asc` |
| 16 | No match (empty content) | `GET /students?keyword=zzzz` |

### Sample response for URL 12
```json
{
  "content": [
    {"id": 8,  "name": "Harsha Vardhan", "email": "harsha@gmail.com",  "department": "ECE", "age": 24, "registrationDate": "2021-07-25"},
    {"id": 5,  "name": "Esha Reddy",     "email": "esha.reddy@gmail.com","department": "CSE","age": 23, "registrationDate": "2022-11-05"},
    {"id": 1,  "name": "Arun Kumar",     "email": "arun.kumar@gmail.com","department": "CSE","age": 20, "registrationDate": "2024-06-15"}
  ],
  "currentPage": 0,
  "pageSize": 3,
  "totalElements": 7,
  "totalPages": 3,
  "hasNext": true,
  "hasPrevious": false,
  "sortedBy": ["age DESC"]
}
```
(Values are illustrative: your ids and counts depend on the data inserted.)

### Sample error response (URL 15)
```json
{"error": "Cannot sort by 'salary'. Allowed fields: [id, name, email, department, age, registrationDate]"}
```
