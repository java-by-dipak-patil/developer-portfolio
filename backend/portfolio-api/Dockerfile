# ---------- Stage 1: build the jar ----------
# Official Maven image: Maven 3.10.2 (same version as mvnw) + JDK 21 preinstalled,
# so the build doesn't need to download Maven itself.
FROM maven:3.10.2-eclipse-temurin-21 AS build
WORKDIR /app

# Copy only the build definition first so dependency downloads are cached
# and only re-run when pom.xml changes.
# --no-transfer-progress keeps logs readable while still showing real errors.
COPY pom.xml ./
RUN mvn -B --no-transfer-progress dependency:go-offline

COPY src ./src
# Tests run outside Docker (they need Docker themselves for Testcontainers).
RUN mvn -B --no-transfer-progress -DskipTests package

# ---------- Stage 2: minimal runtime image ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as a non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/portfolio-api-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
