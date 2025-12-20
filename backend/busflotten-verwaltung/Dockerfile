# --- Build Stage ---
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

# 1. Wir kopieren ALLES (Root: backend, frontend, etc.) in den Container nach /build
COPY . .

# 2. WICHTIG: Wir gehen in den backend-Ordner, wo die Eltern-pom.xml liegt
WORKDIR /build/backend

# 3. Jetzt führen wir den Build im backend-Ordner aus
RUN mvn -B -DskipTests -pl busflotten-verwaltung -am clean package spring-boot:repackage

# --- Runtime Stage ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 4. Pfad angepasst: Das JAR liegt jetzt unter /build/backend/...
COPY --from=builder /build/backend/busflotten-verwaltung/target/*.jar app.jar

# 5. Frontend kopieren (funktioniert jetzt, weil Context = Root ist)
COPY frontend frontend

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]

