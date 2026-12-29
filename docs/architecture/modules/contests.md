# Contests Module

## Purpose

Own contest configuration, lifecycle, schedules, participation rules, and contest-scoped scoring policy.

## Scope

The planned module supports contest creation and publication, start/end scheduling, problem selection, active contest configuration, and configured scoring. Contest registration is represented by the separate Participation module; exact cross-module ownership remains subject to domain decisions.

## Responsibilities

- Manage contest metadata, configured problems, schedules, and lifecycle.
- Expose contest state and participation windows to Participation and Submissions.
- Expose contest-scoped submission eligibility to Submissions.
- Define and apply the contest's scoring policy with Leaderboard.

## Domain Model

Planned concepts include `Contest` and the contest-problem association. `ContestRegistration` belongs to the Participation module. Contest states are `DRAFT`, `UPCOMING`, `ACTIVE`, `ENDED`, and `CANCELLED`. The initial scoring model is ICPC-style.

## Business Rules

- Submissions are rejected outside the permitted participation period unless explicitly authorized.
- Registration uniqueness is enforced where a contest allows one entry per user.
- State transitions respect schedule and administrative permissions.
- Exact ICPC penalty calculation and tie-breaking must be documented before implementation.

## Dependencies

- Identity and Users for participant identity.
- Problems for contest problem configuration.
- Submissions for contest submissions and results.
- Leaderboard for rankings.
- Administration for contest creation and management.
- PostgreSQL for authoritative contest and registration data.

## Public Interfaces

`ContestController`, DTOs, and `ContestService` define proposed discovery/detail/create contracts. Registration is outlined in the Participation module. The controller is an annotated interface, not a registered Spring MVC handler; no service implementation exists.

## Database Design

The contest and contest-problem repository interfaces are persistence ports only. No JPA persistence adapters or contest/registration tables exist. Unique registration constraints, schedules, problem associations, and state transitions remain to be designed.

## Security

Contest administration requires explicit permissions. Participants may view and act only within contest visibility and schedule rules. Administrative privileges do not imply ownership of participant resources.

## Failure Handling

Planned behavior must reject invalid schedule/state transitions and duplicate registrations clearly. Persistence or scoring failures must not be represented as successful registrations or authoritative rankings.

## Testing

Future tests must cover lifecycle/schedule boundaries, registration uniqueness and concurrency, authorization, contest-specific submission eligibility, and scoring-policy integration.

## Implementation Status

**Scaffolded, behavior planned.** Domain records/enums, repository ports, DTOs, service contract, and proposed controller interface exist. Contest persistence, registration, schedule enforcement, scoring, and runtime APIs are not implemented.
