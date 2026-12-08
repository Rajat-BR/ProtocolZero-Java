# ---- Stage 1: build the Spring Boot jar with Java 21 ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Stage 2: run it on a small JRE ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/protocolzero-1.0.0.jar app.jar

# Render injects its own PORT at runtime; application.properties reads ${PORT:8000}.
ENV PORT=8000
EXPOSE 8000
CMD ["java", "-jar", "app.jar"]
