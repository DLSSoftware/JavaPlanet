# Secure Healthcare Information System

Run: mvn spring-boot:run  (MySQL running; database `healthcaredb` is created automatically)
Set MySQL credentials with env vars DB_USERNAME / DB_PASSWORD, or edit application.properties.

Seeded users (Postman -> Authorization -> Basic Auth):
  admin     / Admin@12345    ADMIN   (manages users only, cannot read medical records)
  doctor    / Doctor@12345   DOCTOR  (creates, lists, searches, opens all records)
  patient1  / Patient@12345  PATIENT (own records only)  -> record id 1
  patient2  / Patient@12345  PATIENT (own records only)  -> record id 2

| Method | URL                                   | Allowed             |
|--------|---------------------------------------|---------------------|
| POST   | /api/records                          | DOCTOR              |
| GET    | /api/records                          | DOCTOR              |
| GET    | /api/records/my                       | PATIENT             |
| GET    | /api/records/{id}                     | DOCTOR, owner PATIENT |
| GET    | /api/records/search?diagnosis=...     | DOCTOR              |
| POST   | /api/admin/users                      | ADMIN               |
| POST   | /api/admin/users/{username}/unlock    | ADMIN               |

POST /api/records (doctor)
{"ownerUsername":"patient1","patientName":"Anita Rao","diagnosis":"Asthma","notes":"Use inhaler twice daily"}

POST /api/admin/users (admin)
{"username":"patient3","password":"Strong@2024","role":"PATIENT"}
