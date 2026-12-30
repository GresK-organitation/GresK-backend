# ── 1. Compilación ───────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
# Las dependencias van en su propia capa: solo se descargan si cambia el pom.xml
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ── 2. Ejecución ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Parches de seguridad de Alpine publicados después de la imagen base
RUN apk upgrade --no-cache
RUN addgroup -S gresk && adduser -S -G gresk gresk
COPY --from=build --chown=gresk:gresk /app/target/*.jar app.jar
USER gresk
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
  CMD wget -q -O /dev/null "http://localhost:${SERVER_PORT:-8080}/actuator/health/liveness" || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
