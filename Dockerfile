FROM openjdk:21-jdk-slim
WORKDIR /app
COPY backend/board-game-api/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]