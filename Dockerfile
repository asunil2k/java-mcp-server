# ---- Build Stage ----
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom and source
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src


# Build Spring Boot fat JAR
RUN mvn clean package -DskipTest

# ---- Run Stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy built JAR from build stage
ARG JAR_FILE=target/mcp-server-0.1.0.jar
COPY target/*.jar app.jar

# Expose app port
EXPOSE 4000

# Default command (can override in docker-compose.yml)
ENTRYPOINT ["java", "-jar", "app.jar"]