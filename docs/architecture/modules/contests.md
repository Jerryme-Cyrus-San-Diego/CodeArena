# Contests Module

## Purpose

Own contest configuration, lifecycle, schedules, participation rules, and contest-scoped scoring policy.

## Scope

The planned module supports contest creation and publication, start/end scheduling, problem selection, participant registration, active contest participation, and configured scoring. Participation may become a separate internal boundary as the design is refined.

## Responsibilities

- Manage contest metadata, configured problems, schedules, and lifecycle.
- Enforce contest registration and participation windows.
- Expose contest-scoped submission eligibility to Submissions.
- Define and apply the contest's scoring policy with Leaderboard.

## Domain Model

Planned concepts include `Contest`, `ContestRegistration`, and contest-problem association. Contest states are `DRAFT`, `UPCOMING`, `ACTIVE`, `ENDED`, and `CANCELLED`. The initial scoring model is ICPC-style.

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

No contest API or service is implemented. Planned interfaces include contest discovery/details, registration, administrative lifecycle operations, and contest-submission eligibility checks.

## Database Design

No contest or registration tables exist. Constraints for unique registration, schedules, problem associations, and state transitions remain to be designed.

## Security

Contest administration requires explicit permissions. Participants may view and act only within contest visibility and schedule rules. Administrative privileges do not imply ownership of participant resources.

## Failure Handling

Planned behavior must reject invalid schedule/state transitions and duplicate registrations clearly. Persistence or scoring failures must not be represented as successful registrations or authoritative rankings.

## Testing

Future tests must cover lifecycle/schedule boundaries, registration uniqueness and concurrency, authorization, contest-specific submission eligibility, and scoring-policy integration.

## Implementation Status

**Planned.** Contest, registration, schedule, scoring, and API persistence are not implemented.
