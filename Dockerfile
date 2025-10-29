# Single stage - use the pre-built JAR from build stage
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

## Build stage
#FROM openjdk:21-jdk-slim AS builder
#
#WORKDIR /app
#
## Copying only needed files
#COPY pom.xml .
#COPY mvnw .
#COPY .mvn .mvn
#COPY src src
#
## Build the application
#RUN ./mvnw clean package -DskipTests
#
## Runtime stage
#FROM openjdk:21-jdk-slim
#WORKDIR /app
#COPY --from=builder /app/target/*.jar app.jar
#EXPOSE 8081
#ENTRYPOINT ["java", "-jar", "app.jar"]