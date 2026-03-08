# lottery-system-backend

Spring Boot 3 + MySQL backend scaffold.

## Requirements

- JDK 21
- Maven 3.8+
- MySQL 8+

## Layered Architecture

Current layered structure:

- `controller` - API entry
- `service` - business interfaces
- `service/impl` - business implementations
- `dto` - data transfer objects
- `common` - shared response model
- `entity` - JPA entities (reserved)
- `repository` - JPA repositories (reserved)
- `exception` - exception definitions/handlers (reserved)

## 1) Prepare database

```sql
CREATE DATABASE IF NOT EXISTS openclaw_engineer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'app_user'@'localhost' IDENTIFIED BY 'app_password_change_me';
GRANT ALL PRIVILEGES ON openclaw_engineer.* TO 'app_user'@'localhost';
FLUSH PRIVILEGES;
```

## 2) Configure

Edit `src/main/resources/application.yml` with your DB credentials.

## 3) Run

```bash
mvn spring-boot:run
```

## 4) Verify

- API health: `http://localhost:8080/api/health`
- Actuator health: `http://localhost:8080/actuator/health`

## 5) API Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Health API response example:

```json
{
  "success": true,
  "message": "service is healthy",
  "data": {
    "status": "ok",
    "service": "lottery-system-backend",
    "timestamp": "2026-03-06T17:00:00Z"
  },
  "timestamp": "2026-03-06T17:00:00Z"
}
```
