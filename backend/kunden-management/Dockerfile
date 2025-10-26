# --- Build Stage ---
FROM maven:3.9.11-eclipse-temurin-25-alpine AS builder
WORKDIR /build

# Kopiere das gesamte Backend (damit Parent + andere Module sichtbar sind)
COPY . /build

# Baue nur dieses Modul
RUN mvn -B -DskipTests -pl kunden-management -am package

# --- Runtime Stage ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Kopiere das gebaute JAR
COPY --from=builder /build/kunden-management/target/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

