# Architecture Overview

CodeArena is a Spring Boot modular monolith with independent judging infrastructure planned as a separate worker process. The application owns domain APIs and persistent business records; PostgreSQL is the primary store, Redis provides distributed temporary state, and RabbitMQ transports judging jobs and asynchronous events.

## Module Boundaries and Status

- Account (`code.arena.account`) owns the persistent account entity, identifier uniqueness, and role. Identity/Auth (`code.arena.auth`) owns registration and credential policies, authentication, sessions, and recovery. Users owns profiles and progress views; profile management is not implemented.
- Problems owns problem lifecycle and test cases (**planned**).
- Contests owns scheduling, participation, and scoring configuration (**planned**).
- Submissions owns submission records and lifecycle (**planned**).
- Judging orchestrates asynchronous evaluation and persists outcomes (**planned**).
- Leaderboard calculates and exposes rankings (**planned**).
- Community owns discussions, hints, and solutions (**planned**).
- Administration owns moderation and auditable administrative actions (**planned**).

The implemented authentication feature is a vertical package under `src/main/java/code/arena/auth`, separated into `api`, `application`, `domain`, `infrastructure`, `persistence`, and `security`. The independent account feature is under `src/main/java/code/arena/account`, with `domain` and `persistence` packages. Auth tests are under `src/test/java/code/arena/auth`; shared exception handling remains under `code.arena.shared.exception`. Other domain modules and their resource-specific authorization policies remain planned.
