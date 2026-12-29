# ADR-0001: Modular Monolith Architecture

## Status
Accepted

## Context
CodeArena is a new platform with several related domains. A distributed architecture would add operational complexity without a demonstrated need.

## Decision
Implement the application as a modular monolith, with judging workers remaining independent processes.

## Alternatives Considered
- Microservices: stronger service isolation but higher deployment and operational cost.
- Unstructured monolith: faster initially but difficult to maintain boundaries.

## Rationale
Clear modules preserve domain separation while allowing deployment and transactions to remain simple for the initial release.

## Consequences
Module boundaries must be enforced by package and interface conventions. Implemented authentication classes are grouped under `code.arena.auth`; the persistent account entity and repository are grouped separately under `code.arena.account`. Shared concerns remain under `code.arena.shared`. Cross-module calls should remain explicit. Independent workers still require a resilient broker contract.

## References
- `docs/specs.md`, section 5.1
- `docs/architecture/overview.md`
