# Submissions Module

## Purpose

Preserve participant source submissions and their lifecycle and evaluation outcomes.

## Scope

The planned module accepts source code and a language for a problem or contest problem, records submission metadata, tracks judging state and verdict, and exposes participant-owned history and results.

## Responsibilities

- Validate eligibility and submission input before persistence.
- Persist immutable source and submission metadata.
- Publish judging work through a defined broker contract.
- Receive and persist idempotent judging results.
- Enforce ownership on submission and history reads.

## Domain Model

Planned concepts include `Submission`, language, submission status, verdict, judging attempt, test-case result, and execution metrics. States are `SUBMITTED`, `QUEUED`, `COMPILING`, `JUDGING`, `COMPLETED`, and `FAILED`. Verdicts include `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, `RUNTIME_ERROR`, and `INTERNAL_ERROR`.

## Business Rules

- Each submission belongs to an existing author and problem and receives a unique identifier and timestamp.
- Multiple attempts are allowed; later submissions never overwrite earlier source or results.
- A completed submission has an evaluation verdict.
- Infrastructure failure must not be misreported as a participant programming error.
- A problem is solved only after an `ACCEPTED` verdict.

## Dependencies

- Identity and Users for the authenticated author.
- Problems for problem configuration and availability.
- Contests for participation windows and contest context.
- Judging for execution and results.
- PostgreSQL for authoritative submission history; RabbitMQ is the planned judging transport.

## Public Interfaces

`SubmissionController`, DTOs, and `SubmissionService` define proposed submission, owned-history, and owned-detail contracts. The controller is an annotated interface, not a registered Spring MVC handler; no service implementation or broker contract exists.

## Database Design

`SubmissionRepository` is a persistence port only. No JPA adapter or submission, attempt, or test-result tables exist. Schema, state constraints, idempotency keys, and indexes remain to be designed.

## Security

Only the owner or explicitly authorized personnel may access source and submission details. Hidden test data must not be returned with results. Participant code is untrusted and must only execute in the independent Judging environment, never in the Spring Boot application.

## Failure Handling

Persist submissions before dispatch where feasible. Broker/worker failures must be retried or surfaced as infrastructure failures without corrupting prior results. Duplicate result delivery must be idempotent.

## Testing

Future tests must cover validation, immutable history, ownership isolation, legal status transitions, idempotent result handling, broker failure, and infrastructure-versus-participant verdicts.

## Implementation Status

**Scaffolded, behavior planned.** Domain records/enums, repository port, DTOs, service contract, and proposed controller interface exist. Persistence, lifecycle enforcement, runtime APIs, broker integration, and result handling are not implemented.
