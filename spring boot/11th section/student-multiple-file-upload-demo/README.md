# Student Multiple File Upload Demo

Setup: MySQL on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (run it from the project folder)
- database student_certificate_upload_db is created automatically
- certificates are saved in the "certificates" folder inside the project folder

| Method | URL | Body | Where |
|--------|-----|------|-------|
| POST | http://localhost:8080/students | raw JSON: {"name":"Ravi","email":"ravi@mail.com"} | Postman |
| POST | http://localhost:8080/students/1/certificates | form-data: key "files" (File) - add several files | Postman |
| GET | http://localhost:8080/students/1/certificates | - | Browser/Postman |
| GET | http://localhost:8080/students/1/certificates/1 | - | Browser (downloads the file) |
| DELETE | http://localhost:8080/students/1/certificates/1 | - | Postman |
| GET | http://localhost:8080/students/1 | - | Browser/Postman |
| GET | http://localhost:8080/students | - | Browser/Postman |

Rules: up to 5 files per request, PDF/PNG/JPEG only, max 3MB per file, 10MB per request.
All files are validated first: if one file is invalid, none of them is stored.
