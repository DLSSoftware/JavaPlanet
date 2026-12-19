# Hospital Patient Record Management System
Method-Level Authorization and Advanced Access Control (Spring Boot 3.3, Spring Security 6, MySQL)

## Run
1. Install JDK 17+, Maven 3.9+, MySQL 8.x (running on localhost:3306).
2. Edit `src/main/resources/application.properties` and set your MySQL username/password.
3. `mvn spring-boot:run`  (database `hospital_db` is created automatically; sample data is inserted on first run)

All requests use **HTTP Basic** authentication (Postman: Authorization > Basic Auth).

## Users
| Username     | Password  | Role   | Extra authority |
|--------------|-----------|--------|-----------------|
| admin        | admin123  | ADMIN  | PATIENT_DELETE  |
| dr.rao       | doctor123 | DOCTOR | -               |
| dr.mehta     | doctor123 | DOCTOR | -               |
| nurse.anita  | nurse123  | NURSE  | -               |

Sample patients: 1 Ravi Kumar (dr.rao), 2 Sita Devi (dr.mehta), 3 Arjun Reddy (dr.rao)

## Endpoints (base URL http://localhost:8080)
| Method | URL | Who is allowed | Annotation |
|--------|-----|----------------|------------|
| GET    | /api/me | any logged-in user | - |
| POST   | /api/patients | ADMIN | @PreAuthorize role |
| GET    | /api/patients | ADMIN, NURSE (all); DOCTOR (own patients only) | @PreAuthorize + @PostFilter |
| GET    | /api/patients/{id} | ADMIN, NURSE; DOCTOR only if assigned | @PostAuthorize |
| PUT    | /api/patients/{id}/diagnosis | assigned DOCTOR only | @PreAuthorize + custom bean |
| PUT    | /api/patients/{id}/vitals | NURSE, or assigned DOCTOR | @PreAuthorize combined rule |
| DELETE | /api/patients/{id} | authority PATIENT_DELETE (ADMIN) | hasAuthority |
| GET    | /api/patients/count | ADMIN, DOCTOR | @Secured |
| GET    | /api/patients/ward/{ward} | ADMIN, NURSE | @RolesAllowed |
| POST   | /api/patients/discharge | ADMIN (all ids); DOCTOR (only own patients' ids) | @PreFilter |

## Payloads
POST /api/patients (admin)
```json
{ "name": "Meena Rao", "age": 29, "gender": "Female", "ward": "Orthopedics", "diagnosis": "Fracture", "assignedDoctor": "dr.mehta" }
```
PUT /api/patients/1/diagnosis (dr.rao)
```json
{ "diagnosis": "Stage 1 Hypertension", "treatmentNotes": "Start amlodipine 5 mg, review in 2 weeks" }
```
PUT /api/patients/1/vitals (nurse.anita or dr.rao)
```json
{ "vitals": "BP 140/90, Pulse 78, Temp 98.4 F" }
```
POST /api/patients/discharge (dr.rao or admin)
```json
[1, 2, 3]
```

## Quick tests (expected result)
- nurse.anita  PUT /api/patients/1/diagnosis -> 403
- dr.mehta     GET /api/patients/1           -> 403 (not assigned)
- dr.mehta     GET /api/patients             -> only patient 2
- dr.rao       DELETE /api/patients/1        -> 403 (no PATIENT_DELETE)
- admin        DELETE /api/patients/1        -> 200
- dr.rao       POST /api/patients/discharge [1,2,3] -> {"dischargedCount":2} (id 2 is silently removed)
- no login     any URL                       -> 401
