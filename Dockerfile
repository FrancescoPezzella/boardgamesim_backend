# Build stage
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# Copying only needed files
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
COPY src src

# Build the application
RUN ./mvnw clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]