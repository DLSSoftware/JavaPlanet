Zero-Trust Internal Service Network (mutual TLS)

Start order: inventory-service (8444), payment-service (8445), order-service (8080)
MySQL must be running (user root / password root, change in application.properties).

Certificates are already generated and copied into each service (src/main/resources/certs).
To regenerate them: ./generate-certs.sh   (needs JDK keytool + openssl). Demo password: changeit

Test clients (PEM files for curl) are in test-clients/ :

# 1) Valid identity (order-service certificate)  -> 200
curl --cacert test-clients/ca.crt --cert test-clients/order-service.crt --key test-clients/order-service.key https://localhost:8444/internal/whoami

# 2) No client certificate -> TLS handshake rejected
curl --cacert test-clients/ca.crt https://localhost:8444/internal/whoami

# 3) Certificate from an untrusted (rogue) CA -> TLS handshake rejected
curl --cacert test-clients/ca.crt --cert test-clients/rogue-client.crt --key test-clients/rogue-client.key https://localhost:8444/internal/whoami

# 4) Valid CA-signed certificate but NOT on the allow-list -> 403
curl --cacert test-clients/ca.crt --cert test-clients/reporting-service.crt --key test-clients/reporting-service.key https://localhost:8444/internal/whoami

# 5) Plain HTTP to an mTLS port -> fails
curl http://localhost:8444/internal/whoami

Place an order through the public service:
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"sku":"LAPTOP-001","quantity":1}'
