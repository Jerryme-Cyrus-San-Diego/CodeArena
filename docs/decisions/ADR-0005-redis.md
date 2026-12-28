# ADR-0005: Redis for Distributed Temporary State

## Status
Accepted

## Context
Rate limiting, caching, and leaderboard access require atomic updates and shared state across application instances.

## Decision
Use Redis for distributed rate limits, caching, and performance-sensitive temporary leaderboard state.

## Alternatives Considered
- In-process state: not shared across instances.
- PostgreSQL-only state: correct for authoritative records but too expensive for high-frequency transient operations.

## Rationale
Redis supports low-latency operations and atomic distributed counters. PostgreSQL remains the source of truth.

## Consequences
Redis loss must not lose authoritative business data. Cache and rate-limit behavior must degrade predictably.

## References
- `docs/specs.md`, sections 3.10 and 5.4

