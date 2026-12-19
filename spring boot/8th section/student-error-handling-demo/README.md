# student-error-handling-demo  (8.3 Validation Error Handling)

Spring Boot 3.2.5 + Bean Validation + Spring Data JPA + MySQL (Java 17). REST API only (no HTML pages).

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_error_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082`

---

## 1. Where to run which URL

| URL | Method | Run it in | Purpose |
|-----|--------|-----------|---------|
| `http://localhost:8082/students` | POST | **Postman** (raw -> JSON) | Register a student |
| `http://localhost:8082/students` | GET | Browser or Postman | List all students |
| `http://localhost:8082/students/1` | GET | Browser or Postman | Get one student |
| `http://localhost:8082/students/by-age?age=22` | GET | Browser or Postman | Students of one age (age is validated) |

Browsers can only send GET from the address bar, so every POST test below needs Postman (or curl).
For POST: set method POST, Headers `Content-Type: application/json`, Body -> raw -> JSON.

## 2. Error response format (same for every error)
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed for 2 field(s)",
  "path": "/students",
  "errors": {
    "field1": "message for field1",
    "field2": "message for field2"
  }
}
```
`errors` appears only when there are field-level problems. `timestamp` shows your real time.

## 3. Validation rules

| Field | Rules |
|-------|-------|
| name | required, 3 to 50 characters |
| email | required, valid format, must not already be registered |
| age | required, 18 to 60 |
| mobile | required, 10 digits, starts with 6/7/8/9 |
| course | required, one of Java, Spring Boot, SQL, React, Python |

---

## 4. Test cases (Postman)

### 4.1 Valid student -> 201 Created
POST http://localhost:8082/students
```json
{
  "name": "Arun Kumar",
  "email": "arun.kumar@gmail.com",
  "age": 22,
  "mobile": "9876543210",
  "course": "Java"
}
```
Response:
```json
{"id": 1, "name": "Arun Kumar", "email": "arun.kumar@gmail.com", "age": 22, "mobile": "9876543210", "course": "Java"}
```

### 4.2 Empty body fields -> 400 (all required messages)
POST http://localhost:8082/students
```json
{}
```
Response:
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed for 5 field(s)",
  "path": "/students",
  "errors": {
    "age": "Age is required",
    "course": "Course is required",
    "email": "Email is required",
    "mobile": "Mobile number is required",
    "name": "Name is required"
  }
}
```

### 4.3 Every field wrong -> 400
POST http://localhost:8082/students
```json
{
  "name": "Ab",
  "email": "abc",
  "age": 15,
  "mobile": "12345",
  "course": "Cobol"
}
```
Response `errors`:
```json
{
  "age": "Age must be at least 18",
  "course": "Course must be one of: Java, Spring Boot, SQL, React, Python",
  "email": "Enter a valid email address",
  "mobile": "Mobile number must be 10 digits and start with 6, 7, 8 or 9",
  "name": "Name must be between 3 and 50 characters"
}
```

### 4.4 One field wrong at a time -> 400
Start from the valid payload in 4.1 and change one field. Use a different email each time if 4.1 is already saved.

| Change | `errors` in the response |
|--------|--------------------------|
| `"age": 70` | `{"age": "Age must not be more than 60"}` |
| `"mobile": "5876543210"` | `{"mobile": "Mobile number must be 10 digits and start with 6, 7, 8 or 9"}` |
| `"email": "arun@"` | `{"email": "Enter a valid email address"}` |
| `"course": "java"` | `{"course": "Course must be one of: Java, Spring Boot, SQL, React, Python"}` |

### 4.5 Wrong data type -> 400
POST http://localhost:8082/students
```json
{
  "name": "Arun Kumar",
  "email": "arun2@gmail.com",
  "age": "twenty",
  "mobile": "9876543210",
  "course": "Java"
}
```
Response:
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid value for field 'age'",
  "path": "/students",
  "errors": {
    "age": "Invalid value 'twenty'. Expected type: Integer"
  }
}
```

### 4.6 Broken JSON -> 400
POST http://localhost:8082/students  (note the missing closing brace)
```
{ "name": "Arun Kumar", "email": "arun3@gmail.com"
```
Response:
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Malformed JSON request",
  "path": "/students"
}
```

### 4.7 Duplicate email -> 409 Conflict
Send the valid payload from 4.1 a second time.
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 409,
  "error": "Conflict",
  "message": "Email already registered",
  "path": "/students",
  "errors": {
    "email": "arun.kumar@gmail.com is already registered"
  }
}
```

### 4.8 Student not found -> 404
GET http://localhost:8082/students/99
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id 99",
  "path": "/students/99"
}
```

### 4.9 Wrong type in the URL -> 400
GET http://localhost:8082/students/abc
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid value for parameter 'id'",
  "path": "/students/abc",
  "errors": {
    "id": "Invalid value 'abc'. Expected type: Long"
  }
}
```

### 4.10 Request parameter rules -> 400
GET http://localhost:8082/students/by-age?age=5
```json
{
  "timestamp": "2026-10-08T10:30:15.123",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed for 1 field(s)",
  "path": "/students/by-age",
  "errors": {
    "age": "Age must be at least 18"
  }
}
```
Other checks:
- `GET /students/by-age?age=70` -> `"age": "Age must not be more than 60"`
- `GET /students/by-age` (no age) -> `"age": "Parameter is required"`
- `GET /students/by-age?age=22` -> `[ ...students aged 22... ]`

### 4.11 More valid students
Send each as a separate POST:
```json
{"name": "Bhavya Sri",  "email": "bhavya@outlook.com", "age": 25, "mobile": "9123456780", "course": "Spring Boot"}
{"name": "Charan Teja", "email": "charan@gmail.com",   "age": 19, "mobile": "8899776655", "course": "React"}
```

---

## 5. Using curl
```
curl -i -X POST http://localhost:8082/students -H "Content-Type: application/json" -d "{\"name\":\"Ab\",\"email\":\"abc\",\"age\":15,\"mobile\":\"12345\",\"course\":\"Cobol\"}"
```
