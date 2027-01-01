# Submissions Module

## Purpose

Accept and preserve participant source submissions, expose owner-scoped history and details, and maintain submission lifecycle state and outcomes.

## Scope

The implemented vertical slice supports complete Java programs submitted to published problems. Contest submissions, additional languages, editor functionality, solved-problem summaries, and public submissions are out of scope.

## Responsibilities

- Validate language, source size, problem availability, pagination, and resource ownership.
- Persist an immutable source snapshot and initial submission state.
- Persist a judging outbox event in the same database transaction.
- Expose the caller's paginated history and source-bearing detail.
- Coordinate judging state updates through versioned attempts and leases.

## Domain Model

- `Submission` records author, problem, source, language, submission time, status, verdict, execution metrics, dispatch version, and lease expiry.
- `SubmissionLanguage` currently permits `JAVA`.
- `SubmissionStatus`: `QUEUED`, `COMPILING`, `JUDGING`, `COMPLETED`, and `FAILED` are active lifecycle states; `SUBMITTED` remains a reserved enum value.
- `SubmissionVerdict`: accepted, participant failure verdicts, and `INTERNAL_ERROR` for exhausted infrastructure retries.
- `JudgingOutboxEvent` records a dispatch version and publish timestamp.
- `JudgingAttempt` records each worker claim; `TestCaseResult` records a verdict and metrics per attempted test case.

Submissions belong to an Account and a Problem. Attempts and outbox events belong to a Submission; test-case results belong to an attempt and a Problem test case.

## Business Rules

- Only `JAVA` is accepted; source must be at most 131,072 UTF-8 bytes by default.
- Only published problems are submittable. The source must be a complete Java program whose entry point is `Main`.
- Submission and outbox rows are written transactionally. The submission remains `QUEUED` until a worker claims its current dispatch version.
- Source, author, problem, language, and submitted timestamp are immutable. Multiple submissions create independent history.
- Only an authenticated owner's detail includes source. History and submission summary responses do not expose source.
- A completed submission has a participant-facing verdict; infrastructure failures end as `FAILED` / `INTERNAL_ERROR` only after bounded retries.
- Stale or duplicate dispatch versions cannot claim a submission.

## Dependencies

- Identity supplies `AccountPrincipal`; Users does not own submission state.
- Problems supplies published status, execution limits, and sample/hidden cases to the worker.
- Judging owns the worker orchestration, result persistence, and sandbox adapter.
- PostgreSQL is authoritative storage; RabbitMQ transports durable, versioned job messages.

## Public Interfaces

Runtime API, rooted at `/api/v1/submissions`:

- `POST /` accepts `{problemId, sourceCode, language}` and returns `202 Accepted` with a source-free queued summary.
- `GET /` returns the authenticated owner's paginated history (`page` default 0, `size` default 20, maximum 100).
- `GET /{submissionId}` returns source and result details only for the owner; non-owned and missing IDs both return 404.

`SubmissionService` is the application boundary. The API derives the author from `AccountPrincipal`; callers cannot choose an author ID. Internal broker messages contain submission ID plus schema and dispatch versions.

## Database Design

Flyway V5 creates `arena_submission`, `arena_judging_outbox`, `arena_judging_attempt`, and `arena_test_case_result`. Submission rows have restrictive Account/Problem foreign keys, language/status/verdict checks, a positive dispatch-version constraint, and an author/time index. Outbox dispatch versions and attempt numbers are unique per submission. Result rows are unique per attempt/test case and reference a retained Problem test case. See [database schema](../../database/schema.md).

## Security

Protected API access uses the server-managed authenticated session; POST also requires CSRF. Author identity always comes from the security principal. Responses do not expose other users' source or hidden test data. Source is treated as untrusted and is executed only by the separate Judging worker in its gVisor-configured container runtime.

## Failure Handling

Problem and submission lookup failures map to 404; invalid language, source size, or pagination maps to 400. Database failure rolls back both the new submission and its outbox row. A broker or worker infrastructure failure is retried with a new dispatch version, up to the configured attempt limit; stale leases are recovered. An outbox event may be delivered more than once, so worker claim is idempotent by submission and dispatch version.

## Testing

`SubmissionServiceImplTests` covers UTF-8 byte limits, published-problem eligibility, language rejection, and save/outbox behavior. `ProblemApiTests` covers draft rejection, HTTP 202 submission, owner-only source access, source-free summaries, and persisted outbox creation. `PostgreSqlIntegrationTests` exercises submission/outbox persistence against PostgreSQL. `JudgingOutboxPublisherTests` covers publisher ACK/NACK behavior. Judging unit tests cover token comparison and stale/unsupported dispatch messages. Real RabbitMQ delivery and gVisor execution remain operational validation targets.

## Implementation Status

**Implemented for Java submissions to published Problems.** Runtime API, persistence, transactional outbox, lifecycle data, and worker integration are present. Contest submission context, non-Java languages, and broader progress views remain future work; end-to-end external infrastructure validation is pending.
