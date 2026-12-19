# Build the jar first: mvn clean package -DskipTests
FROM eclipse-temurin:17-jre

# Run as a normal (non-root) user
RUN groupadd -r app && useradd -r -g app app
WORKDIR /app
COPY target/production-ready-app-0.0.1-SNAPSHOT.jar app.jar
USER app

EXPOSE 8443
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]

# Run (secrets are passed at run time and are NOT stored in the image):
# docker run -p 8443:8443 \
#   -e SPRING_PROFILES_ACTIVE=prod -e DB_HOST=<mysql-host> -e DB_PASSWORD=*** \
#   -e KEYSTORE_PASSWORD=*** -e BOOTSTRAP_PASSWORD=*** \
#   -v /secure/certs:/app/certs:ro production-ready-app
