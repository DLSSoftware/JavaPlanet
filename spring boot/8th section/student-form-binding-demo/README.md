# student-form-binding-demo  (8.1 Form Data Binding)

Spring Boot 3.2.5 + Thymeleaf + Spring Data JPA + MySQL (Java 17)

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_form_db` is created automatically.
2. `mvn spring-boot:run`
3. Open the form: `http://localhost:8082/students/register`

---

## 1. Pages and URLs

| # | Purpose | Method | URL |
|---|---------|--------|-----|
| 1 | Show the Student Registration form | GET | `http://localhost:8082/students/register` |
| 2 | Submit the form (binds fields to a Student object) | POST | `http://localhost:8082/students/register` |
| 3 | List registered students (HTML table) | GET | `http://localhost:8082/students` |
| 4 | List registered students (JSON, to verify binding) | GET | `http://localhost:8082/students/json` |
| 5 | Bind single fields with @RequestParam | POST | `http://localhost:8082/students/quick-register` |

## 2. How each form field is bound

| Form field | HTML control | Java field | Binding |
|------------|--------------|------------|---------|
| name | text input | `String name` | direct |
| email | email input | `String email` | direct |
| age | number input | `Integer age` | text converted to Integer |
| dateOfBirth | date input | `LocalDate dateOfBirth` | `yyyy-MM-dd` converted to LocalDate |
| gender | radio buttons | `String gender` | one value |
| department | drop-down | `String department` | one value |
| courses | checkboxes | `List<String> courses` | many values with the same name |
| address | textarea | `String address` | direct |

---

## 3. POST payloads

### Using the browser
Open `http://localhost:8082/students/register`, fill the form and click **Register**.
Sample values:
- Full Name: Arun Kumar
- Email: arun.kumar@gmail.com
- Age: 20
- Date of Birth: 2004-05-12
- Gender: Male
- Department: CSE
- Courses: Java, Spring Boot
- Address: Hyderabad, Telangana

### Using Postman
`POST http://localhost:8082/students/register`
Body type: **x-www-form-urlencoded** (NOT raw JSON; this endpoint binds form data)

| Key | Value |
|-----|-------|
| name | Arun Kumar |
| email | arun.kumar@gmail.com |
| age | 20 |
| dateOfBirth | 2004-05-12 |
| gender | Male |
| department | CSE |
| courses | Java |
| courses | Spring Boot |
| address | Hyderabad, Telangana |

(Add the key `courses` twice, once per selected course.)

### Using curl
```
curl -i -X POST http://localhost:8082/students/register \
  -d "name=Arun Kumar" \
  -d "email=arun.kumar@gmail.com" \
  -d "age=20" \
  -d "dateOfBirth=2004-05-12" \
  -d "gender=Male" \
  -d "department=CSE" \
  -d "courses=Java" \
  -d "courses=Spring Boot" \
  -d "address=Hyderabad, Telangana"
```
Response: `302` redirect to `/students` (the list page shows the success message).

More sample students (same keys, different values):

| name | email | age | dateOfBirth | gender | department | courses | address |
|------|-------|-----|-------------|--------|------------|---------|---------|
| Bhavya Sri | bhavya@outlook.com | 22 | 2002-08-21 | Female | ECE | SQL, React | Vijayawada |
| Charan Teja | charan.teja@gmail.com | 19 | 2005-01-10 | Male | MECH | Python | Warangal |

### Quick register (@RequestParam binding)
`POST http://localhost:8082/students/quick-register`
Body type: **x-www-form-urlencoded**

| Key | Value |
|-----|-------|
| name | Divya Rani |
| email | divya@college.edu |
| department | ECE |

(`department` is optional and defaults to CSE.)

Sample response:
```json
{
  "id": 4,
  "name": "Divya Rani",
  "email": "divya@college.edu",
  "age": null,
  "dateOfBirth": null,
  "gender": null,
  "department": "ECE",
  "courses": [],
  "address": null
}
```

## 4. Verify the binding
`GET http://localhost:8082/students/json`
```json
[
  {
    "id": 1,
    "name": "Arun Kumar",
    "email": "arun.kumar@gmail.com",
    "age": 20,
    "dateOfBirth": "2004-05-12",
    "gender": "Male",
    "department": "CSE",
    "courses": ["Java", "Spring Boot"],
    "address": "Hyderabad, Telangana"
  }
]
```
