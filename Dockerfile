# Build stage
FROM openjdk:21-jdk-slim AS builder

WORKDIR /app

# Copying only needed files
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
COPY board-game-api/pom.xml board-game-api/
COPY board-game-api/src board-game-api/src

# Build the specific part of the application
RUN ./mvnw clean package -DskipTests -pl board-game-api

# Runtime stage
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY --from=builder /app/board-game-api/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]