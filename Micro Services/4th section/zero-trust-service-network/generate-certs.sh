#!/bin/bash
# Generates a private Certificate Authority and one certificate per service.
# Requires: JDK (keytool) and openssl.  Demo password for every store: changeit
set -e
cd "$(dirname "$0")"
PASS=changeit
OUT=certs-build
rm -rf $OUT test-clients
mkdir -p $OUT test-clients
cd $OUT

# ---------- 1. Internal Root CA (the single trust anchor) ----------
keytool -genkeypair -alias ca -keyalg RSA -keysize 2048 -validity 825 \
  -dname "CN=Internal Root CA, O=Zero Trust Demo" \
  -ext bc:c -ext ku:c=keyCertSign,cRLSign \
  -keystore ca.p12 -storetype PKCS12 -storepass $PASS
keytool -exportcert -alias ca -keystore ca.p12 -storepass $PASS -rfc -file ca.crt

# Truststore: contains ONLY the CA certificate. Anyone whose certificate is signed by this CA is trusted.
keytool -importcert -alias ca -file ca.crt -keystore truststore.p12 -storetype PKCS12 -storepass $PASS -noprompt

# ---------- 2. Issue a certificate for a service ----------
# issue <name> <signing-ca-keystore> <ca-cert>
issue() {
  NAME=$1; CAKS=$2; CACRT=$3
  keytool -genkeypair -alias $NAME -keyalg RSA -keysize 2048 -validity 825 \
    -dname "CN=$NAME, O=Zero Trust Demo" -ext "SAN=dns:localhost,ip:127.0.0.1" \
    -keystore $NAME.p12 -storetype PKCS12 -storepass $PASS
  keytool -certreq -alias $NAME -keystore $NAME.p12 -storepass $PASS \
    -ext "SAN=dns:localhost,ip:127.0.0.1" -file $NAME.csr
  keytool -gencert -alias ca -keystore $CAKS -storepass $PASS -infile $NAME.csr -outfile $NAME.crt -rfc -validity 825 \
    -ext "SAN=dns:localhost,ip:127.0.0.1" -ext "EKU=serverAuth,clientAuth" -ext "KU=digitalSignature,keyEncipherment"
  keytool -importcert -alias ca -file $CACRT -keystore $NAME.p12 -storepass $PASS -noprompt
  keytool -importcert -alias $NAME -file $NAME.crt -keystore $NAME.p12 -storepass $PASS
}

issue order-service     ca.p12 ca.crt
issue inventory-service ca.p12 ca.crt
issue payment-service   ca.p12 ca.crt
# Valid certificate, but for a service that is NOT on the allow-list (used for the 403 test)
issue reporting-service ca.p12 ca.crt

# ---------- 3. A rogue CA that the services do NOT trust (used for the handshake-failure test) ----------
keytool -genkeypair -alias ca -keyalg RSA -keysize 2048 -validity 825 \
  -dname "CN=Rogue CA, O=Attacker" -ext bc:c -ext ku:c=keyCertSign,cRLSign \
  -keystore rogue-ca.p12 -storetype PKCS12 -storepass $PASS
keytool -exportcert -alias ca -keystore rogue-ca.p12 -storepass $PASS -rfc -file rogue-ca.crt
issue rogue-client rogue-ca.p12 rogue-ca.crt

# ---------- 4. Copy only what each service needs (a service never gets another service's private key) ----------
for S in order-service inventory-service payment-service; do
  mkdir -p ../$S/src/main/resources/certs
  cp $S.p12 truststore.p12 ../$S/src/main/resources/certs/
done

# ---------- 5. PEM files for curl tests ----------
for C in order-service reporting-service rogue-client; do
  openssl pkcs12 -in $C.p12 -nodes -nocerts -passin pass:$PASS -out ../test-clients/$C.key 2>/dev/null
  cp $C.crt ../test-clients/$C.crt
done
cp ca.crt ../test-clients/ca.crt
cd ..
rm -rf $OUT
echo "Certificates generated."
