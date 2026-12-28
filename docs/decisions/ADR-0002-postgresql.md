# ADR-0002: PostgreSQL as Primary Database

## Status
Accepted

## Context
CodeArena needs reliable relational data, uniqueness constraints, transactional submission updates, and broad query support.

## Decision
Use PostgreSQL as the primary persistent data store.

## Alternatives Considered
- Another relational database: compatible requirements but less preferred in the project stack.
- Document database: weaker fit for relational contest, submission, and authorization data.

## Rationale
PostgreSQL provides transactional integrity, constraints, indexing, and mature Spring/JPA support.

## Consequences
Schema changes require migrations and local infrastructure is required for integration tests. Redis and RabbitMQ remain non-authoritative stores.

## References
- `docs/specs.md`, sections 5.2 and 5.4

