# College Management System — Backend

Spring Boot 3 / Java 17 REST API. See the [root README](../README.md) for full setup instructions.

## Quick Start

```bash
mvn clean install
mvn spring-boot:run
```

API base URL: `http://localhost:8080/api`
Swagger UI: `http://localhost:8080/api/swagger-ui/index.html`

## Configuration

All configuration is environment-variable driven (see `src/main/resources/application.properties`):

| Variable               | Default                      | Description                          |
|-------------------------|-------------------------------|----------------------------------------|
| `SERVER_PORT`            | `8080`                        | HTTP port                             |
| `DB_HOST`                | `localhost`                   | PostgreSQL host                       |
| `DB_PORT`                | `5432`                        | PostgreSQL port                       |
| `DB_NAME`                | `college_management_db`       | Database name                         |
| `DB_USERNAME`            | `postgres`                    | Database user                         |
| `DB_PASSWORD`            | `postgres`                    | Database password                     |
| `DDL_AUTO`               | `validate`                    | Hibernate DDL strategy                |
| `SHOW_SQL`                | `false`                       | Log SQL statements                    |
| `CORS_ALLOWED_ORIGINS`   | `http://localhost:5173,http://localhost:3000` | Comma-separated allowed origins |
| `LOG_LEVEL`               | `DEBUG`                       | Application log level                 |

Activate a profile with `-Dspring.profiles.active=prod` (or `dev`).

## Running Tests

```bash
mvn test
```

Tests use an in-memory H2 database in PostgreSQL-compatibility mode, so no external database is required to run the test suite.

## Packaging

```bash
mvn clean package
java -jar target/college-management-system.jar
```
