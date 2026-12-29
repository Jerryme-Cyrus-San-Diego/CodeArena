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

Tests activate the `test` profile, which overrides database settings with an in-memory H2 PostgreSQL-compatible database; Flyway is disabled and Docker is not required. Main application security settings remain active under this profile.

## Local Session Cookie

The session cookie is `Secure` by default. To test a future browser session over local plain HTTP, set `SESSION_COOKIE_SECURE=false` in the local process environment. Do not use this override outside local development; HTTPS deployments must retain the secure-cookie setting.
