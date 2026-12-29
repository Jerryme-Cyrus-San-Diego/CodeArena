# Participation Module

## Purpose

Own participant registration and participation eligibility for contests, separated from contest configuration and scoring.

## Scope

The planned module handles contest registration and cancellation where supported, duplicate-registration prevention, and eligibility checks needed by contest submissions. It does not own contest schedules, configured problems, or scoring policy.

## Responsibilities

- Associate an Account with a Contest through a registration.
- Enforce registration uniqueness and contest eligibility.
- Provide registration state to Contests and Submissions through explicit interfaces.
- Keep participant-specific rules out of generic contest configuration.

## Domain Model

The proposed aggregate is `ContestRegistration`, associated with one Account and one Contest. Registration status, cancellation, and eligibility rules remain TBD.

## Business Rules

- Prevent duplicate registrations when a contest permits only one entry per user.
- Enforce contest visibility, eligibility, and registration windows in the backend.
- Reject participation when the contest's configured rules do not permit it.

## Dependencies

- Account and Identity for participant identity and authentication context.
- Contests for contest state, visibility, schedule, and eligibility configuration.
- Submissions for contest participation checks.
- PostgreSQL for future authoritative registration persistence.

## Public Interfaces

`ParticipationController`, registration DTOs, and `ParticipationService` define a proposed registration contract at `POST /api/v1/contests/{contestId}/registrations`. The annotated controller interface is not a registered Spring MVC handler. No cancellation route or service implementation is defined.

## Database Design

`ContestRegistrationRepository` is a persistence port only. No JPA adapter, registration table, foreign keys, unique constraint, or migration exists. Registration ownership and lifecycle must be resolved before persistence is implemented.

## Security

Registration requires an authenticated participant. Enforce contest access and eligibility server-side; callers must not register another account on their behalf.

## Failure Handling

Future behavior must distinguish missing/unavailable contests, closed registration, ineligible participants, duplicate registration, and persistence failures. Failures must not appear as successful registrations.

## Testing

Future tests must cover authentication, contest eligibility and schedule boundaries, duplicate requests, concurrent uniqueness, and interaction with contest submission rules.

## Implementation Status

**Scaffolded, behavior planned.** Domain record, repository port, DTOs, service contract, and proposed controller interface exist. Registration behavior, persistence, eligibility enforcement, and runtime APIs are not implemented.
