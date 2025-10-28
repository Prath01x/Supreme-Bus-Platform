# --- Build Stage ---
FROM maven:3.9.11-eclipse-temurin-25-alpine AS builder
WORKDIR /build

# Kopiere das gesamte Backend (Parent + Module)
COPY . /build

# Baue nur dieses Modul
RUN mvn -B -DskipTests -pl ticketversand -am package

# --- Runtime Stage ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Kopiere das gebaute JAR
COPY --from=builder /build/ticketversand/target/*.jar app.jar

# Optionales Log-Verzeichnis
RUN mkdir -p /var/log/versand
VOLUME ["/var/log/versand"]

EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]

