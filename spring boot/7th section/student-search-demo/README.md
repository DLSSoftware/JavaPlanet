# student-search-demo  (7.3 Search)

Spring Boot 3.2.5 + Spring Data JPA + MySQL (Java 17)

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_search_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082`

All searches ignore upper/lower case. An empty result returns `[]`.

---

## 1. POST endpoints (insert data first)

### POST http://localhost:8082/students/bulk
Content-Type: application/json
```json
[
  {"name": "Arun Kumar",  "email": "arun.kumar@gmail.com",   "department": "CSE",  "age": 20},
  {"name": "Bhavya Sri",  "email": "bhavya@outlook.com",     "department": "CSE",  "age": 22},
  {"name": "Charan Teja", "email": "charan.teja@gmail.com",  "department": "ECE",  "age": 19},
  {"name": "Divya Rani",  "email": "divya@college.edu",      "department": "ECE",  "age": 21},
  {"name": "Esha Reddy",  "email": "esha.reddy@gmail.com",   "department": "CSE",  "age": 23},
  {"name": "Farhan Ali",  "email": "farhan@college.edu",     "department": "MECH", "age": 20},
  {"name": "Gayatri Devi","email": "gayatri@outlook.com",    "department": "CIVIL","age": 22},
  {"name": "Arunima Rao", "email": "arunima@college.edu",    "department": "MECH", "age": 24}
]
```

### POST http://localhost:8082/students
Content-Type: application/json
```json
{"name": "Indu Priya", "email": "indu@gmail.com", "department": "CSE", "age": 21}
```

---

## 2. GET endpoints (search)

| # | Purpose | URL |
|---|---------|-----|
| 1 | All students | `GET /students` |
| 2 | Name contains "arun" (Arun Kumar, Arunima Rao) | `GET /students/search/name?name=arun` |
| 3 | Name contains "devi" | `GET /students/search/name?name=devi` |
| 4 | Email contains "gmail" | `GET /students/search/email?email=gmail` |
| 5 | Email contains "college.edu" | `GET /students/search/email?email=college.edu` |
| 6 | Department exactly "CSE" | `GET /students/search/department?department=CSE` |
| 7 | Department exactly "mech" (case ignored) | `GET /students/search/department?department=mech` |
| 8 | Keyword in name OR email OR department | `GET /students/search/keyword?keyword=cse` |
| 9 | Keyword "outlook" (matches email) | `GET /students/search/keyword?keyword=outlook` |
| 10 | Combined: name + department | `GET /students/search?name=arun&department=CSE` |
| 11 | Combined: email + department | `GET /students/search?email=gmail&department=CSE` |
| 12 | Combined: name + email + department | `GET /students/search?name=a&email=college&department=MECH` |
| 13 | No filters (returns all students) | `GET /students/search` |

### Sample response for `GET /students/search/name?name=arun`
```json
[
  {"id": 1, "name": "Arun Kumar",  "email": "arun.kumar@gmail.com", "department": "CSE",  "age": 20},
  {"id": 8, "name": "Arunima Rao", "email": "arunima@college.edu",  "department": "MECH", "age": 24}
]
```
