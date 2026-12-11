# Build the executable Spring Boot jar with the project's Java 21 toolchain.
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

COPY . .
RUN chmod +x mvnw && ./mvnw -B -ntp package

# Minimal runtime image; the app runs as an unprivileged user.
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app

RUN useradd --system --uid 10001 --user-group --create-home appuser
COPY --from=build --chown=appuser:appuser /workspace/bootstrap/target/unou-backend-exec.jar /app/app.jar

USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:InitialRAMPercentage=25.0", "-jar", "/app/app.jar"]
