# Development Setup

## Requirements

- Java 21
- Maven Wrapper
- Docker Desktop or a compatible Docker engine

## Local Infrastructure

Start PostgreSQL, Redis, and RabbitMQ:

```powershell
docker compose up -d
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Run tests:

```powershell
.\mvnw.cmd test
```

Tests use an in-memory H2 PostgreSQL-compatible database and do not require Docker. Flyway is disabled in tests.

