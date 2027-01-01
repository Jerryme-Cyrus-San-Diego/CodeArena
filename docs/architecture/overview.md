# Architecture Overview

CodeArena is a Spring Boot modular monolith with independent judging infrastructure planned as a separate worker process. The application owns domain APIs and persistent business records; PostgreSQL is the primary store, Redis provides distributed temporary state, and RabbitMQ transports judging jobs and asynchronous events.

## Module Boundaries and Status

- Account (`code.arena.account`) owns the persistent account entity, identifier uniqueness, and role. Identity/Auth (`code.arena.auth`) owns registration and credential policies, authentication, sessions, and recovery. Users owns profiles and progress views; the profile slice is implemented while progress views remain planned.
- Problems owns problem authoring, review, publication, samples/hidden cases, hints, and published discovery (**implemented; judging integration remains planned**).
- Contests and Participation own schedules, registration, and scoring configuration (**scaffolded; behavior planned**).
- Submissions owns submission records and lifecycle (**scaffolded; behavior planned**).
- Judging orchestrates asynchronous evaluation and persists outcomes (**scaffolded; workers and behavior planned**).
- Leaderboard calculates and exposes rankings (**scaffolded; scoring/projection planned**).
- Community owns discussions, hints, and solutions (**scaffolded; behavior planned**).
- Administration owns explicit permission grants and append-only audit persistence (**partially implemented; moderation behavior planned**).
- Notifications owns user-facing system notifications (**scaffolded; delivery behavior planned**).

The implemented authentication feature is a vertical package under `src/main/java/code/arena/auth`, separated into `api`, `application`, `domain`, `infrastructure`, `persistence`, and `security`. The independent account feature is under `src/main/java/code/arena/account`, with `domain` and `persistence` packages. Users and Problems have runtime controllers and application services; both persist through JPA/Flyway under their feature packages. Remaining planned modules retain compile-ready domain records, repository ports, DTOs, service contracts, and proposed controller interfaces without persistence adapters or runtime implementations. Auth tests are under `src/test/java/code/arena/auth`; profile tests are under `src/test/java/code/arena/users`; problem API tests are under `src/test/java/code/arena/problems`; shared exception handling remains under `code.arena.shared.exception`.

Administration permission grants are loaded when credentials are authenticated. A user's `ADMIN` account marker does not bypass scoped permission checks. Password reset expires sessions tracked by the local application instance after its database transaction commits; session storage is not yet shared across instances.
