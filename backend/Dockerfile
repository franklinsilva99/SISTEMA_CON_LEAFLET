# Dockerfile del backend (multi-stage: build con Maven, runtime con JRE)
# Requiere Java 17, Spring Boot 3.2.x

# ---- Stage 1: build ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Copia primero los POMs para cachear dependencias
COPY pom.xml ./
COPY domain/pom.xml ./domain/
COPY application/pom.xml ./application/
COPY infrastructure/pom.xml ./infrastructure/

# Descarga dependencias (si fallo de red tolerable, se omite este paso)
RUN mvn -B -q -e dependency:go-offline -pl domain,application,infrastructure || true

# Copia el código fuente y construye
COPY domain/src ./domain/src
COPY application/src ./application/src
COPY infrastructure/src ./infrastructure/src

RUN mvn -B clean package -DskipTests

# ---- Stage 2: runtime ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

COPY --from=build /workspace/infrastructure/target/sistema-leaflet-backend.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]