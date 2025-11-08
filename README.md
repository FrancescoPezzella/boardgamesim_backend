# Board Game Simulator API

Spring Boot REST API for managing board game sessions, gameplay, and user authentication.

## Tech Stack

- **Java 21**
- **Spring Boot 3.5.6**
- **MySQL** (with H2 for testing)
- **JWT** authentication
- **Flyway** database migrations
- **Maven**

## Setup

1. **Prerequisites**
   - JDK 21
   - Maven
   - MySQL 8.0+

2. **Database Configuration**
   - Create MySQL database: `boardgame_db`
   - Update `application.properties` with your database credentials

3. **Run**
   API runs on `http://localhost:8081`

## API Endpoints

- **Auth**: `/auth/register`, `/auth/login`
- **Games**: `/games` (CRUD operations)
- **Sessions**: `/sessions` (create, join, start sessions)
- **Gameplay**: `/gameplay/{sessionId}/roll`, `/gameplay/{sessionId}/move`, `/gameplay/{sessionId}/resolve-action`, `/gameplay/{sessionId}/state`
- **Users**: `/users` (user management)
- **Metadata**: `/api/v1/metadata/get-metadata`

