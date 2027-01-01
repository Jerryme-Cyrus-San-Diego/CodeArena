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

Most tests activate the `test` profile, which uses an in-memory H2 PostgreSQL-compatible database and runs the real Flyway migrations. `PostgreSqlIntegrationTests` starts PostgreSQL 17 with Testcontainers and exercises migrations and HTTP error mapping against PostgreSQL; it is skipped when Docker is unavailable locally. CI runs with Docker and executes the complete `verify` lifecycle.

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

Authentication tests mirror this layout under `src/test/java/code/arena/auth`. Shared exception handling remains under `code.arena.shared.exception`. Submissions and Judging are implemented as a Java-only vertical slice under
`code.arena.submissions` and `code.arena.judging`; other functional modules
remain planned until their runtime implementations exist.

## RabbitMQ Configuration

Compose and Spring Boot use the same `RABBITMQ_USER` and `RABBITMQ_PASSWORD` variables. Local Compose defaults both to `codearena`; set stronger values in the ignored `.env` file for local environments. Production credentials must come from a secret manager.

Run the API with the default profile; its scheduled transactional-outbox
publisher sends pending submission jobs to RabbitMQ. The worker is a separate
non-web process and must run on Linux with Docker configured for the `runsc`
gVisor runtime and access to the selected Java 21 JDK image:

```powershell
$env:SPRING_PROFILES_ACTIVE = "judging-worker"
.\mvnw.cmd spring-boot:run
```

Unset `SPRING_PROFILES_ACTIVE` when starting the API. The worker must connect to
the same PostgreSQL and RabbitMQ services as the API. Its temporary directory
must be accessible to the Docker daemon for bind mounts. The current Windows
development setup cannot run the production sandbox: use a Linux host with
gVisor for a real judging smoke test. Worker container execution is not
verified merely by starting the application context or running H2 tests.

## Administrative Access

No public grant-management endpoint exists. Provision an initial administrator and insert only the required scoped rows in `arena_admin_permission` using a controlled database procedure. For example, after replacing the placeholder with the intended account UUID, this grants moderation only:

```sql
UPDATE arena_account
SET role = 'ADMIN'
WHERE id = '<account-id>'::uuid;

INSERT INTO arena_admin_permission (id, account_id, permission, granted_at)
SELECT gen_random_uuid(), id, 'MODERATION', CURRENT_TIMESTAMP
FROM arena_account
WHERE id = '<account-id>'::uuid;
```

Use `PROBLEM_REVIEW` or `CONTEST_MANAGEMENT` only when those scopes are needed. An account's `ADMIN` marker alone does not grant administrative authorities. Grants are loaded on authentication, so changes take effect after the affected user logs in again.

## User Profiles

Profile rows are created lazily on the first authenticated profile read or update. The API exposes the fixed image keys `default`, `algorithm`, `brackets`, `binary`, and `terminal`; the client maps each key to a predefined image asset. Profile fields are public to authenticated users, while Account identity and credential details remain private.

## SMTP Configuration

Password-recovery messages use SMTP and are delivered asynchronously. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`, and an HTTPS `PASSWORD_RESET_URL` in deployed environments. SMTP authentication and STARTTLS are enabled by default; configure credentials with a secret manager and do not commit them. `PASSWORD_RESET_TOKEN_TTL` defaults to `PT30M`.

`SMTP_AUTH` and `SMTP_STARTTLS` can override the SMTP authentication and STARTTLS flags. Keep both enabled for production mail transport.

## Local Session Cookie

The session cookie is `Secure` by default. To test a browser session over local plain HTTP, set `SESSION_COOKIE_SECURE=false` in the local process environment. Do not use this override outside local development; HTTPS deployments must retain the secure-cookie setting.
