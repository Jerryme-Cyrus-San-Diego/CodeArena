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

Tests activate the `test` profile, which overrides database settings with an in-memory H2 PostgreSQL-compatible database and runs the real Flyway migrations. Docker is not required.

## Code Layout

Authentication and account security are grouped as a feature under `src/main/java/code/arena/auth`:

- `api`: HTTP controllers and request/response contracts.
- `application`: identity use cases, ports, and events.
- `domain`: account and password-reset entities.
- `infrastructure`: SMTP adapter and mail executor configuration.
- `persistence`: Spring Data repositories.
- `security`: Spring Security configuration.

The persistent account model is a separate feature under `src/main/java/code/arena/account`:

- `domain`: account entity and role.
- `persistence`: account repository.

Authentication tests mirror this layout under `src/test/java/code/arena/auth`. Shared exception handling remains under `code.arena.shared.exception`. Other functional modules are documented as planned until implementation exists.

## SMTP Configuration

Password-recovery messages use SMTP and are delivered asynchronously. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`, and an HTTPS `PASSWORD_RESET_URL` in deployed environments. SMTP authentication and STARTTLS are enabled by default; configure credentials with a secret manager and do not commit them. `PASSWORD_RESET_TOKEN_TTL` defaults to `PT30M`.

`SMTP_AUTH` and `SMTP_STARTTLS` can override the SMTP authentication and STARTTLS flags. Keep both enabled for production mail transport.

## Local Session Cookie

The session cookie is `Secure` by default. To test a browser session over local plain HTTP, set `SESSION_COOKIE_SECURE=false` in the local process environment. Do not use this override outside local development; HTTPS deployments must retain the secure-cookie setting.
