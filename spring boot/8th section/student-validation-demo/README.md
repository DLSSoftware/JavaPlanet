# student-validation-demo  (8.2 Bean Validation)

Spring Boot 3.2.5 + Thymeleaf + Bean Validation + Spring Data JPA + MySQL (Java 17)

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_validation_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082`

---

## 1. Where to run which URL

| URL | Method | Run it in | What happens |
|-----|--------|-----------|--------------|
| `http://localhost:8082/students/register` | GET | Browser | Shows the registration form |
| `http://localhost:8082/students/register` | POST | Browser (submit the form) | Valid: saved, then redirect to the list. Invalid: form shown again with red messages |
| `http://localhost:8082/students` | GET | Browser | Table of registered students |
| `http://localhost:8082/students/json` | GET | Browser or Postman | Registered students as JSON |
| `http://localhost:8082/students/api` | POST | Postman (or curl) | JSON API. Valid: 201 + saved student. Invalid: 400 + error messages |

---

## 2. Validation rules

| Field | Rules | Annotations |
|-------|-------|-------------|
| name | required, 3 to 50 characters | `@NotBlank`, `@Size(min=3, max=50)` |
| email | required, valid email format | `@NotBlank`, `@Email` |
| age | required, 18 to 60 | `@NotNull`, `@Min(18)`, `@Max(60)` |
| mobile | required, 10 digits, starts with 6/7/8/9 | `@NotBlank`, `@Pattern("^[6-9][0-9]{9}$")` |
| course | required, one of Java, Spring Boot, SQL, React, Python | `@NotBlank`, `@Pattern("Java|Spring Boot|SQL|React|Python")` |

---

## 3. Test in the browser (form)
1. Open `http://localhost:8082/students/register`
2. Click **Register** with everything empty: you see five "required" messages.
3. Try invalid values, for example:
   - Name: `Ab`  -> "Name must be between 3 and 50 characters"
   - Email: `abc`  -> "Enter a valid email address"
   - Age: `15`  -> "Age must be at least 18"
   - Mobile: `12345`  -> "Mobile number must be 10 digits and start with 6, 7, 8 or 9"
4. Enter valid values and register:
   - Name: Arun Kumar
   - Email: arun.kumar@gmail.com
   - Age: 22
   - Mobile: 9876543210
   - Course: Java

---

## 4. Test in Postman (JSON API)

### POST http://localhost:8082/students/api
Headers: `Content-Type: application/json`  |  Body: **raw -> JSON**

#### Valid payload (returns 201 Created)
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
{
  "id": 1,
  "name": "Arun Kumar",
  "email": "arun.kumar@gmail.com",
  "age": 22,
  "mobile": "9876543210",
  "course": "Java"
}
```

#### Invalid payload (returns 400 Bad Request)
```json
{
  "name": "Ab",
  "email": "abc",
  "age": 15,
  "mobile": "12345",
  "course": "Cobol"
}
```
Response (field order may vary):
```json
{
  "name": "Name must be between 3 and 50 characters",
  "email": "Enter a valid email address",
  "age": "Age must be at least 18",
  "mobile": "Mobile number must be 10 digits and start with 6, 7, 8 or 9",
  "course": "Course must be one of: Java, Spring Boot, SQL, React, Python"
}
```

#### Empty payload (returns 400 Bad Request)
```json
{}
```
Response (field order may vary):
```json
{
  "name": "Name is required",
  "email": "Email is required",
  "age": "Age is required",
  "mobile": "Mobile number is required",
  "course": "Course is required"
}
```

#### One field wrong at a time (each returns 400)
| Change | Message |
|--------|---------|
| `"age": 70` | Age must not be more than 60 |
| `"mobile": "5876543210"` | Mobile number must be 10 digits and start with 6, 7, 8 or 9 |
| `"mobile": "98765"` | Mobile number must be 10 digits and start with 6, 7, 8 or 9 |
| `"email": "arun@"` | Enter a valid email address |
| `"course": "java"` | Course must be one of: Java, Spring Boot, SQL, React, Python (case matters) |

More valid students:
```json
{"name": "Bhavya Sri",  "email": "bhavya@outlook.com", "age": 25, "mobile": "9123456780", "course": "Spring Boot"}
{"name": "Charan Teja", "email": "charan@gmail.com",   "age": 19, "mobile": "8899776655", "course": "React"}
```
(Send each one as a separate POST.)

### Using curl
```
curl -i -X POST http://localhost:8082/students/api -H "Content-Type: application/json" -d "{\"name\":\"Ab\",\"email\":\"abc\",\"age\":15,\"mobile\":\"12345\",\"course\":\"Cobol\"}"
```

---

## 5. Check saved data
`GET http://localhost:8082/students/json` (browser or Postman) or open `http://localhost:8082/students`.
Only valid students are saved. Invalid ones never reach the database.
