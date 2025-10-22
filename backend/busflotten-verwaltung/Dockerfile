# --- Build Stage ---
FROM maven:3.9.11-eclipse-temurin-25-alpine AS builder
WORKDIR /build

# Kopiere das gesamte Backend (Parent + Module)
COPY . /build

# Baue nur dieses Modul
RUN mvn -B -DskipTests -pl busflotten-verwaltung -am package

# --- Runtime Stage ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Kopiere das gebaute JAR
COPY --from=builder /build/busflotten-verwaltung/target/*.jar app.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]

