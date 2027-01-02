# System Design

## Runtime Components

- Spring Boot modular monolith: Web API, domain packages, persistence, and authentication. The implemented authentication vertical is grouped under `code.arena.auth`; shared error handling is under `code.arena.shared.exception`.
- PostgreSQL: authoritative business data.
- Redis: distributed rate-limit state and performance-sensitive temporary state.
- RabbitMQ: durable asynchronous judging jobs and dead-letter queue.
- Judging workers: separate non-web Spring process, enabled with the `judging-worker` profile; Linux/Docker with gVisor and the selected Java 21 image is required for real execution.

## Submission Flow

1. The authenticated API validates Java source and published-problem eligibility.
2. One PostgreSQL transaction stores immutable source and a versioned outbox row.
3. The API-process publisher sends a persistent job to RabbitMQ and marks the outbox row published.
4. A separate `judging-worker` process claims only the current queued dispatch version, then compiles and evaluates test cases in Linux Docker containers using gVisor (`runsc`).
5. The worker persists per-test results, final verdict, and available metrics. Duplicate/stale jobs are no-ops.
6. Infrastructure failure or an expired lease creates a new dispatch version for bounded retry; exhausted retries produce `FAILED` / `INTERNAL_ERROR`.

The initial judge accepts a complete Java 21 `Main` program and compares
whitespace-separated output tokens exactly. The gVisor runtime disables
network access and limits filesystem, privileges, CPU, memory, process count,
execution time, and captured output. The API returns source-free summaries;
only the owner detail endpoint returns source.

## Deployment

Docker Compose provides local PostgreSQL, Redis, and RabbitMQ services. The Spring application uses environment variables with local development defaults.

## Security Baseline

The Identity module (`code.arena.auth`) persists accounts in PostgreSQL and uses BCrypt credentials with server-managed sessions. Registration, login, CSRF bootstrap, and password recovery are explicitly allowlisted; protected routes require authentication. State-changing requests retain CSRF protection. Session fixation protection rotates identifiers, and session cookies are `HttpOnly`, `SameSite=Lax`, and `Secure` by default. Unauthenticated protected API requests receive HTTP 401. Security response headers include a restrictive Content Security Policy, frame denial, and `no-referrer`.

Password-reset tokens are persisted as hashes with expiry and atomically consumed. Reset email events are emitted after the database commits and delivered by a bounded in-process executor through the `IdentityMailSender` port. This avoids blocking HTTP requests; the recovery endpoint returns the same status for known and unknown accounts but does not guarantee timing equalization. Delivery is not durable: production deployments should add a transactional outbox before requiring guaranteed delivery or running multiple application instances. Session storage is not distributed; use sticky sessions or adopt a shared session repository before horizontal scaling.

Password-reset completion expires registered sessions on the current application instance after commit; a shared session repository is still required for cross-instance revocation. Administration stores explicit `PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, and `MODERATION` grants and immutable audit records. Initial grants are manually provisioned; no administration runtime handler or grant-management API exists. The Users profile slice stores a lazy, one-to-one profile with display name, bio, and a fixed image key. Authenticated users can read public profile fields; only the owner can update, using the account UUID from the principal. Email verification, CORS, authentication/registration rate limiting, and profile statistics remain unimplemented.

## Error Handling

REST errors use Spring Problem Details. `GlobalExceptionHandler` adds timestamps to standard Problem Details responses and maps `CodeArenaBaseException` to its configured HTTP status and error code.

## Problem Management Flow

Authenticated authors create draft problems with sample and hidden test cases.
They may submit drafts/rejected problems for review. A user with
`PROBLEM_REVIEW` can inspect hidden cases, approve/reject with retained
feedback, and archive published problems. Review state and the corresponding
Administration audit record are written transactionally. Published browse and
detail responses explicitly project sample cases only; hidden test cases are
not part of participant DTOs. Published problems are immutable, and corrections
require a replacement problem.

## Module Implementation Status

Identity registration, authentication, session logout, CSRF bootstrap, and
email-based account recovery are implemented. Users profile read/update and
public profile reads are implemented with persistence. Problems is implemented
as a runtime author/review/publication vertical slice. Submissions exposes
owner-scoped Java submission, history, and source-detail APIs, with a
transactional outbox. Judging has worker orchestration, retry/lease recovery,
and a gVisor-backed sandbox adapter; RabbitMQ integration and Linux gVisor
smoke execution have been verified in the development environment, including
an end-to-end accepted submission. PostgreSQL persistence is covered by the
CI Testcontainers suite. Deployment-specific and adversarial sandbox validation
remain outstanding. Administration has scoped
permission and audit persistence but no runtime moderation workflow. Other
feature packages contain compile-ready domain and layer contracts only:
repository interfaces are ports, controller interfaces describe proposed
routes, and runtime handlers and persistence adapters are absent. See
individual module documents and `docs/domain-entity-outline.md` for their scope
and unresolved contracts.
