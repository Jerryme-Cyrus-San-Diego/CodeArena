# Changelog

## Unreleased

- Initialized the CodeArena Spring Boot foundation.
- Added local PostgreSQL, Redis, and RabbitMQ Compose services.
- Added environment-based datasource, Redis, RabbitMQ, JPA, and Flyway configuration.
- Added baseline architecture, database, API, development, and module documentation.
- Added a server-managed session security baseline with CSRF protection, secure cookie defaults, and security response headers.
- Added security tests and documented the authentication decision and current limitations.
- Implemented account registration, session login/logout, CSRF bootstrap, and email-based password recovery.
- Added the Flyway identity schema, API and module contracts, recovery tests, and credential/recovery ADR.
- Hardened password-reset secret handling and documented recovery timing and token-consumption behavior.
- Grouped authentication implementation and tests under the dedicated `code.arena.auth` feature package.
- Separated account entity, role, and persistence into the dedicated `code.arena.account` feature package.
- Expanded module documentation to distinguish implemented identity behavior from planned domain modules and record each module's scope, boundaries, contracts, data, security, failures, and tests.
- Added compile-ready structural contracts for SRS domain modules, an entity/layer outline, proposed API route documentation, and explicit scaffold-only status; no non-identity runtime endpoints or schema were added.
- Removed a conflicting duplicate set of legacy domain-layer files found during full-project compilation; the feature-first scaffold layout now compiles without adding speculative runtime behavior.
- Replaced hand-written domain-model accessors with Lombok getters/setters while preserving getter-only access for Account and password-reset tokens.
- Mapped identity exceptions to shared Problem Details, allowed servlet error dispatch, exposed account UUIDs through the authentication principal, and invalidated locally registered sessions after committed password resets.
- Added scoped administrative permission grants, immutable audit-record persistence, and least-privilege authority loading; runtime grant management and moderation handlers remain planned.
- Added principal and validation requirements to protected controller contracts, documented pagination conventions, aligned RabbitMQ environment variables, and added PostgreSQL Testcontainers coverage in CI.
- Implemented the Problems vertical slice: author-owned drafts, review/rejection history, published browse/detail, reviewer-only decisions/archive, sample/hidden test-case persistence, hints, and audit records.
- Added PostgreSQL migration V4, H2 and Testcontainers problem lifecycle/security tests, and documented the accepted publication and hidden-test visibility policy in ADR-0013.
- Implemented lazy UserProfile persistence, owner-only profile updates, authenticated public profile reads, a fixed image-key catalog, profile validation, PostgreSQL migration V3, and H2/PostgreSQL integration coverage.
- Added a spec-traceable implementation checklist with completed, partial, outstanding, and future-scope items.
- Added boundary tests for registration username lengths, profile validation/CSRF/lazy creation, and problem validation/review/pagination edges.
- Implemented Java submission APIs, publisher-confirmed transactional RabbitMQ outbox dispatch, versioned judging attempts, lease-based recovery, and a Linux gVisor Docker sandbox; added V5 persistence schema and focused H2/PostgreSQL API, service, comparator, and idempotency tests.
- Documented the submission/judging runtime contracts, database schema, Linux worker setup, and accepted decisions for outbox recovery and gVisor isolation (ADR-0014 and ADR-0015).
- Added RabbitMQ container integration coverage for publisher confirms, listener decoding, and unroutable outbox events; expanded recovery/attempt-limit tests and added opt-in Linux `runsc` sandbox smoke tests.
- Verified RabbitMQ integration and opt-in Linux `runsc` smoke tests in WSL, plus an end-to-end accepted submission through the API, broker, worker, and sandbox.
