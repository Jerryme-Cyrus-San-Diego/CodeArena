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
- Added a spec-traceable implementation checklist with completed, partial, outstanding, and future-scope items.
