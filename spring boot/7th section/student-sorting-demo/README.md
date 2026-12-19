# student-sorting-demo  (7.2 Sorting)

Spring Boot 3.2.5 + Spring Data JPA + MySQL (Java 17)

## Run
1. Start MySQL and set username/password in `src/main/resources/application.properties`
   (database `student_sort_db` is created automatically).
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8080`

Sortable fields: `id`, `name`, `age`, `department`, `registrationDate`
Direction values: `asc` (default) or `desc`. Any other field returns `400` with an error message.

---

## 1. POST endpoints (insert data first)

### POST http://localhost:8080/students/bulk
Content-Type: application/json
```json
[
  {"name": "Arun",    "age": 20, "department": "CSE",  "registrationDate": "2024-06-15"},
  {"name": "Bhavya",  "age": 22, "department": "CSE",  "registrationDate": "2023-08-01"},
  {"name": "Charan",  "age": 19, "department": "ECE",  "registrationDate": "2025-01-10"},
  {"name": "Divya",   "age": 21, "department": "ECE",  "registrationDate": "2024-02-20"},
  {"name": "Esha",    "age": 23, "department": "CSE",  "registrationDate": "2022-11-05"},
  {"name": "Farhan",  "age": 20, "department": "MECH", "registrationDate": "2024-09-12"},
  {"name": "Gayatri", "age": 22, "department": "CSE",  "registrationDate": "2025-03-03"},
  {"name": "Harsha",  "age": 24, "department": "ECE",  "registrationDate": "2021-07-25"}
]
```

### POST http://localhost:8080/students
Content-Type: application/json
```json
{"name": "Indu", "age": 21, "department": "MECH", "registrationDate": "2024-04-18"}
```
If `registrationDate` is left out, today's date is saved.

---

## 2. GET endpoints (sorting)

| # | Purpose | URL |
|---|---------|-----|
| 1 | Fixed sort: name A-Z (from method name) | `GET /students/sorted/name` |
| 2 | Sort by name ascending | `GET /students/sort?field=name&direction=asc` |
| 3 | Sort by name descending | `GET /students/sort?field=name&direction=desc` |
| 4 | Sort by age ascending | `GET /students/sort?field=age&direction=asc` |
| 5 | Sort by age descending | `GET /students/sort?field=age&direction=desc` |
| 6 | Sort by registration date, newest first | `GET /students/sort?field=registrationDate&direction=desc` |
| 7 | Sort by registration date, oldest first | `GET /students/sort?field=registrationDate&direction=asc` |
| 8 | Multiple fields: department A-Z, then age high to low | `GET /students/sort/multiple?orders=department:asc,age:desc` |
| 9 | Multiple fields: age ascending, then name A-Z | `GET /students/sort/multiple?orders=age:asc,name:asc` |
| 10 | CSE students, newest registration first | `GET /students/department/CSE/sort?field=registrationDate&direction=desc` |
| 11 | Sorting + paging: age > 19, page 1, 4 per page | `GET /students/older?age=19&page=0&size=4&sort=age,desc&sort=name,asc` |
| 12 | Invalid field (returns 400) | `GET /students/sort?field=salary` |

### Sample error response (URL 12)
```json
{"error": "Cannot sort by 'salary'. Allowed fields: [id, name, age, department, registrationDate]"}
```
