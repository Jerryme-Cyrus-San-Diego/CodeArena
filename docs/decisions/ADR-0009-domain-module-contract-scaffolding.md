# ADR-0009: Feature-First Domain-Module Contract Scaffolding

## Status
Accepted

## Context
The SRS defines multiple domain modules, but several domain boundaries and persistence policies are still unresolved. The project needs a consistent package structure and compile-ready contracts without implying that proposed functionality or schemas already work.

## Decision
Organize each planned domain module by feature, with `api`, `api.dto`, `application`, `domain`, and `persistence` packages as needed. Scaffold only SRS-derived records/enums, repository ports, DTOs, service interfaces, and controller interfaces for specified use cases. Treat repository interfaces as ports rather than Spring Data implementations. Annotated controller interfaces describe proposed routes but are not runtime Spring MVC handlers until implemented and registered through concrete controllers. Create repositories around aggregate roots and do not add CRUD operations for every child concept.

Leave unresolved fields, aggregate ownership, state transitions, and persistence rules explicitly TBD. Do not add JPA mappings, migrations, runtime endpoints, or success-shaped stub implementations merely to complete a layer.

## Alternatives Considered
- Implement all domain modules end-to-end immediately: rejected because core SRS policies and data relationships are not yet decided.
- Add generic CRUD repositories and controllers for every candidate entity: rejected because it invents behavior and exposes internal concepts as public APIs.
- Defer all source structure until every domain decision is final: rejected because a compile-ready package/layer outline is useful while clearly marked as nonfunctional.

## Rationale
This approach makes module ownership and intended interfaces visible while preserving the SRS as the source of truth. Ports and interfaces keep unresolved persistence/runtime decisions open and avoid creating false claims of feature completion.

## Consequences
- Planned modules have a consistent feature-first source layout and compile-time contracts.
- These interfaces do not provide working endpoints, business behavior, persistence, or database schema.
- Implementations must finalize TBD domain decisions, add appropriate adapters/migrations, enforce authorization and validation, and add behavior-focused tests before features are marked implemented.
- Controller interfaces must not be treated as available API documentation without the proposed-only warning.

## References
- [`docs/specs.md`](../specs.md)
- [`docs/domain-entity-outline.md`](../domain-entity-outline.md)
- [`docs/api/api-contracts.md`](../api/api-contracts.md)
- [`docs/database/schema.md`](../database/schema.md)
