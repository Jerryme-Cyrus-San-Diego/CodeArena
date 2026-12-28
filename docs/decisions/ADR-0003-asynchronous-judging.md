# ADR-0003: Asynchronous Judging Architecture

## Status
Accepted

## Context
Compilation and execution are long-running operations and must not block HTTP request threads or execute in the application process.

## Decision
The API persists submissions, publishes judging jobs, and returns quickly. Independent workers execute submissions and report results.

## Alternatives Considered
- Synchronous judging: simple but blocks API threads and prevents isolation.
- Direct worker HTTP calls: couples the API to worker availability and lacks durable retry behavior.

## Rationale
Durable asynchronous delivery allows retries and keeps untrusted code outside the application process.

## Consequences
Job contracts must be idempotent, duplicate delivery must be handled, and stuck submissions require reconciliation.

## References
- `docs/specs.md`, sections 3.4 and 3.5

