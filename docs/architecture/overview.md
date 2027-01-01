# Architecture Overview

CodeArena is a Spring Boot modular monolith with a separately runnable judging
worker. The API owns domain use cases and persistent business records.
PostgreSQL is authoritative storage, Redis is configured for future distributed
temporary state, and RabbitMQ transports asynchronous judging jobs.

## Module Boundaries and Status

- Account (`code.arena.account`) owns the persistent account entity, identifier uniqueness, and role. Identity/Auth (`code.arena.auth`) owns registration, credentials, authentication, sessions, and recovery.
- Users owns profiles and progress views; profile read/update is implemented, while progress views remain planned.
- Problems owns authoring, review, publication, samples/hidden cases, hints, and published discovery; runtime APIs, JPA persistence, and authorization are implemented.
- Submissions owns immutable Java source submissions, owner-scoped APIs/history, lifecycle, and transactional outbox persistence; implemented for published problems.
- Judging owns versioned job handling, attempts/results, bounded retry/recovery, and Linux gVisor container execution; operational broker and gVisor verification remains outstanding.
- Contests and Participation own schedules, registration, and scoring (**scaffolded; behavior planned**).
- Leaderboard calculates and exposes rankings (**scaffolded; scoring/projection planned**).
- Community owns discussions, hints, and solutions (**scaffolded; behavior planned**).
- Administration owns explicit permission grants and audit persistence (**partially implemented; moderation behavior planned**).
- Notifications owns user-facing system notifications (**scaffolded; delivery behavior planned**).

The implemented features use feature-first packages under `src/main/java/code/arena` with API, application, domain, persistence, and infrastructure layers as needed. Authentication tests are under `src/test/java/code/arena/auth`; profile tests under `users`; problem API tests under `problems`; focused submission and judging tests are in the respective feature packages. Shared exception handling remains under `code.arena.shared.exception`.

Administration permission grants are loaded when credentials are authenticated. An account's `ADMIN` marker does not bypass scoped permission checks. Password reset expires sessions tracked by the local application instance after its database transaction commits; session storage is not yet shared across instances.

## Submission and Judging Boundary

The API validates and transactionally stores a submission plus its outbox event.
The API publisher sends a persistent, versioned RabbitMQ job. A separate JVM
with the `judging-worker` profile claims work against PostgreSQL and executes
untrusted `Main` Java programs in Linux Docker containers using the gVisor
`runsc` runtime. Job dispatch versions and leases make duplicate/stale messages
safe and recover interrupted work. The API never executes participant code.

The sandbox disables network access and applies filesystem, privilege,
resource, timeout, and output-capture limits. A production worker host must
provide Docker with gVisor and must keep its Docker daemon and credentials
outside the untrusted execution boundary. See the [system design](system-design.md),
[submission module](modules/submissions.md), [judging module](modules/judging.md),
and [ADRs](../decisions/README.md).
