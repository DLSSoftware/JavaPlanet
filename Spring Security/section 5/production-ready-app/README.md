# Production-Ready Enterprise Application

HTTPS (TLS 1.2/1.3), secrets from environment variables, security logging, Actuator monitoring, deployment controls.

## Run (development)
1. Start MySQL (database `productiondb` is created automatically). Set DB_USERNAME / DB_PASSWORD if not root/root.
2. mvn spring-boot:run
3. Use HTTPS: https://localhost:8443   (http://localhost:8080 redirects to https)

certs/keystore.p12 is a SELF-SIGNED DEV certificate (password: changeit). In Postman turn OFF
Settings -> "SSL certificate verification". With curl use -k. NEVER use this file in production,
and never commit real keystores to Git (certs/ is in .gitignore).

## Run (production profile)
export SPRING_PROFILES_ACTIVE=prod DB_PASSWORD=... KEYSTORE_PASSWORD=... BOOTSTRAP_PASSWORD=...
(optional) KEYSTORE_PATH=file:/secure/certs/keystore.p12  KEYSTORE_ALIAS=...  DB_HOST=...
java -jar target/production-ready-app-0.0.1-SNAPSHOT.jar
The prod profile has no default secrets, so the app will not start if one is missing.
It uses ddl-auto=validate: run the app once with the default profile first so the tables exist.

## Users (Basic Auth). Password = BOOTSTRAP_PASSWORD (dev default: Change-Me-2024!)
admin (ADMIN) | user (USER) | ops (OPS)

## URLs
GET  /api/invoices            USER, ADMIN
GET  /api/invoices/{id}       USER, ADMIN
POST /api/invoices            ADMIN
GET  /actuator/health         anyone (status only); OPS sees details
GET  /actuator/health/liveness, /readiness   anyone
GET  /actuator/info, /metrics, /prometheus   OPS
GET  /actuator/metrics/app.security.login.failures   OPS
GET  /actuator/metrics/app.security.access.denied    OPS

POST /api/invoices
{"invoiceNumber":"INV-1003","customerName":"Initech","amount":2500.50,"status":"PENDING"}

Logs: logs/security.log (LOGIN_FAILED, ACCESS_DENIED, INVOICE_CREATED, ...)
