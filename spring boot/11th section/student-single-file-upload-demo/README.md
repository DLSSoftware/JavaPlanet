# Student Single File Upload Demo

Setup: MySQL on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run
- database student_file_db is created automatically
- uploaded images are saved in the "uploads" folder inside the project folder (file.upload-dir)

| Method | URL | Body | Where |
|--------|-----|------|-------|
| POST | http://localhost:8080/students | raw JSON: {"name":"Ravi","email":"ravi@mail.com"} | Postman |
| POST | http://localhost:8080/students/1/profile-image | form-data: key "file" (type File) | Postman |
| GET | http://localhost:8080/students/1/profile-image | - | Browser |
| GET | http://localhost:8080/students/1 | - | Browser/Postman |
| GET | http://localhost:8080/students | - | Browser/Postman |
| DELETE | http://localhost:8080/students/1/profile-image | - | Postman |

Rules: one file per request, PNG/JPEG/GIF only, max 2MB.
