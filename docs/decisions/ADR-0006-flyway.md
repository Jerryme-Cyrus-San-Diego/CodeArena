# ADR-0006: Flyway Database Migrations

## Status
Accepted

## Context
PostgreSQL schema changes must be repeatable, reviewable, and deployable across environments.

## Decision
Use Flyway for versioned database migrations.

## Alternatives Considered
- Hibernate DDL auto: convenient locally but unsuitable for controlled production migrations.
- Liquibase: capable but adds more tooling than the project currently requires.

## Rationale
Flyway provides versioned SQL migrations and straightforward Spring integration.

## Consequences
Production environments use migration validation and versioned SQL files. JPA must not generate or update schemas in production.

## References
- `docs/specs.md`, section 9

