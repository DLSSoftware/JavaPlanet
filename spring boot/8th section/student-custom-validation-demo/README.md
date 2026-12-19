# student-custom-validation-demo  (8.4 Custom Validation)

Spring Boot 3.2.5 + Bean Validation + Spring Data JPA + MySQL (Java 17). REST API only.

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_admission_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082`

## Where to run which URL
| URL | Method | Run it in |
|-----|--------|-----------|
| `http://localhost:8082/students` | POST | **Postman** (Body -> raw -> JSON, header `Content-Type: application/json`) |
| `http://localhost:8082/students` | GET | Browser or Postman |

## The custom rule (file: `entity/AdmissionEligible.java`)
A student is eligible for admission only if BOTH are true:

| Rule | Condition |
|------|-----------|
| Age | between 17 and 25 |
| Marks | at least the cutoff of the chosen course |

| Course | Cutoff marks |
|--------|--------------|
| Engineering | 70 |
| Science | 65 |
| Commerce | 55 |
| Arts | 50 |

Any other course name is rejected.
Standard rules also apply: name, age, marks and course are required; marks must be 0 to 100.

---

## POST payloads  (POST http://localhost:8082/students)

### 1. Eligible student -> 201 Created
```json
{"name": "Arun Kumar", "age": 20, "marks": 82, "course": "Engineering"}
```
Response:
```json
{"id": 1, "name": "Arun Kumar", "age": 20, "marks": 82, "course": "Engineering"}
```

### 2. Marks below the course cutoff -> 400
```json
{"name": "Bhavya Sri", "age": 19, "marks": 55, "course": "Engineering"}
```
Response:
```json
{"marks": "Marks 55 are below the cutoff of 70 for Engineering"}
```

### 3. Age outside the allowed range -> 400
```json
{"name": "Charan Teja", "age": 30, "marks": 90, "course": "Science"}
```
Response:
```json
{"age": "Age must be between 17 and 25 for admission"}
```

### 4. Age and marks both fail -> 400
```json
{"name": "Divya Rani", "age": 16, "marks": 40, "course": "Arts"}
```
Response:
```json
{
  "age": "Age must be between 17 and 25 for admission",
  "marks": "Marks 40 are below the cutoff of 50 for Arts"
}
```

### 5. Unknown course -> 400
```json
{"name": "Esha Reddy", "age": 21, "marks": 88, "course": "Law"}
```
Response:
```json
{"course": "Course must be one of: Engineering, Science, Commerce, Arts"}
```

### 6. Missing values (standard rules) -> 400
```json
{}
```
Response:
```json
{
  "age": "Age is required",
  "course": "Course is required",
  "marks": "Marks are required",
  "name": "Name is required"
}
```

### 7. Marks out of range (standard rule) -> 400
```json
{"name": "Farhan Ali", "age": 20, "marks": 150, "course": "Commerce"}
```
Response:
```json
{"marks": "Marks must be between 0 and 100"}
```

### 8. Exactly on the limits -> 201 Created (both are eligible)
```json
{"name": "Gayatri Devi", "age": 17, "marks": 70, "course": "Engineering"}
{"name": "Harsha Vardhan", "age": 25, "marks": 50, "course": "Arts"}
```
(Send each as a separate POST.)

## Check saved data
`GET http://localhost:8082/students` in the browser. Only eligible students are saved.
