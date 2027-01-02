# CodeArena Implementation Checklist

This checklist tracks implementation against [`specs.md`](specs.md), the source of truth for requirements. It covers the initial scope, quality requirements, architecture, testing, and development phases. A checked item means there is implementation or project evidence for it; documentation alone does not count as feature implementation.

**Status key:** `[x]` implemented; `[ ]` outstanding; `[~]` partially implemented; `[Future]` explicitly excluded from the initial release or reserved for a future release.

The domain-foundation scaffolds provide compile-ready contracts for planned modules. Users, Problems, Submissions, and Judging have implemented vertical slices; Administration has permission/audit persistence, while other module contracts remain scaffolds. RabbitMQ integration, Linux gVisor smoke execution, and an end-to-end accepted submission have been verified in the development environment; deployment hardening and broader adversarial testing remain. See the [domain entity outline](domain-entity-outline.md) and [session handoff](session_handoff.md).

## 0. Project Goals and Scope — SRS Sections 1–2

- [ ] Deliver the full competitive-programming platform experience: individual problem solving, scheduled competitions, community contribution, reliable judging, progress tracking, fairness, and scalable maintainability. The detailed work is tracked below.
- [~] Initial included scope is defined by SRS Section 2.1; account/authentication and the basic profile slice are implemented, while the other included capabilities remain open below.
- [x] Keep these SRS initial-release exclusions out of the implementation: media uploads, user-uploaded profile pictures, AI solutions/predictive completion, additional languages, team competitions, mobile applications, public third-party APIs, and paid subscriptions.

## 1. Foundation and Shared Capabilities

- [x] Java 21 / Spring Boot application and Maven Wrapper.
- [x] Modular-monolith application baseline; no microservice decomposition.
- [x] Docker Compose definitions for PostgreSQL, Redis, and RabbitMQ.
- [x] Environment-based PostgreSQL, Redis, RabbitMQ, SMTP, session, and Flyway settings.
- [x] PostgreSQL schema migration support through Flyway; identity through submission/judging migrations are applied in H2 tests.
- [x] Test profile uses H2 and runs the Flyway migration with Hibernate schema validation.
- [x] Shared Spring Problem Details handling, including custom exception status and error-code mapping.
- [x] Baseline project, architecture, database, API, development, module, and ADR documentation.
- [ ] Verify Docker Compose services and application startup together in an environment with a working Docker daemon.
- [~] Establish PostgreSQL Testcontainers coverage for identity, administration, profiles, problem lifecycle, and submission/outbox persistence; RabbitMQ broker integration tests cover confirmed publication, listener decoding, and unroutable delivery.
- [x] Add a CI workflow that runs the Maven verification lifecycle, including PostgreSQL Testcontainers.

## 2. Functional Requirements — SRS Section 3

### 2.1 Identity, Account, and Users — SRS 3.1

- [x] Register accounts with validated usernames, emails, and passwords.
- [x] Enforce case-insensitive username/email uniqueness, including database constraint handling.
- [x] Hash credentials with BCrypt; never return account persistence entities or credential fields from the registration response.
- [x] Authenticate by username or email and return a generic invalid-credentials response.
- [x] Establish server-managed sessions, rotate the session identifier after login, and invalidate the session at logout.
- [x] Require authentication for protected routes; explicitly allow the implemented registration, login, CSRF bootstrap, and recovery routes.
- [x] Require CSRF protection for state-changing requests and expose a non-cacheable CSRF bootstrap endpoint.
- [x] Support non-enumerating password-recovery responses and expiring, one-time reset tokens delivered by email.
- [x] Represent regular and administrative account roles; public registration assigns only `USER`.
- [x] Define explicit administrative permission grants and load only those authorities; grant-management workflows remain manual.
- [~] Enforce resource ownership and permission checks for implemented profile and problem operations; remaining domain resources are outstanding.
- [x] Implement authenticated self-profile viewing/updating and authenticated public profile reads, with ownership enforced from `AccountPrincipal`.
- [x] Provide a fixed predefined profile-image catalog and validate selected keys.
- [ ] Implement user statistics, solved/attempted problem summaries, submission history, and contest participation views.
- [ ] Decide and implement verified-email onboarding, account lockout, and authentication/registration rate limits.

### 2.2 Problem Management — SRS 3.2

- [x] Browse and view published problems; filter by difficulty with bounded pagination.
- [x] Show problem statements, descriptions, constraints, samples, supported language, and execution limits.
- [ ] Track a user's previous attempts and solving status.
- [x] Model and enforce Draft, Pending Review, Published, Rejected, and Archived states.
- [x] Restrict problem approval/rejection and archiving to `PROBLEM_REVIEW` administrators.
- [x] Persist problem author, publication status, hints, sample cases, hidden test cases, and review history.
- [x] Keep hidden test-case content out of participant API responses and validation errors.

### 2.3 Code Editor and Submissions — SRS 3.3

- [ ] Provide an integrated editor with syntax highlighting, formatting, basic editing, and language-specific syntax support.
- [x] Accept complete Java program submissions associated with an author and published problem; contest submissions remain future work.
- [x] Persist original source, language, timestamp, unique ID, and evaluation history; never overwrite earlier submissions.
- [x] Support multiple attempts for a problem.
- [x] Implement submission states: `SUBMITTED`, `QUEUED`, `COMPILING`, `JUDGING`, `COMPLETED`, and `FAILED`.
- [x] Implement verdicts: `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, `RUNTIME_ERROR`, and `INTERNAL_ERROR`.
- [x] Ensure completed submissions have verdicts and infrastructure errors are not mislabeled as participant errors.

### 2.4 Automated Judging — SRS 3.4

- [x] Implement standard-input/output judging for complete Java programs; function-based judging remains future scope.
- [x] Validate and persist submissions, publish judging jobs through a transactional outbox, consume them in independent workers, and persist results and available execution metrics.
- [x] Evaluate multiple test cases with documented whitespace-token output comparison.
- [x] Keep hidden test cases out of participant APIs; provide controlled test input to workers.
- [x] Enforce CPU, memory, and execution-time limits.
- [x] Execute untrusted code outside the Spring Boot process in Linux Docker containers configured with gVisor.
- [x] Restrict worker filesystem/network access and container privileges; deployments must keep secrets and Docker-daemon access outside the untrusted execution boundary.
- [x] Isolate executions and clean up temporary execution resources.
- [x] Recover worker interruption and expired leases; compilation and runtime infrastructure failures have separate handling.
- [x] Define bounded retry/reconciliation behavior and make duplicate/stale job delivery idempotent.
- [x] Exercise RabbitMQ broker publication/listener delivery and real gVisor execution on Linux; an end-to-end accepted submission was also verified through the API, broker, worker, and sandbox.

### 2.5 Submission History and Progress — SRS 3.5

- [x] Expose owned submission history, verdicts, timestamps, and available execution-time/memory metrics; submission source is returned only from owner detail.
- [ ] Show solved, attempted-but-unsolved, and failed problems.
- [ ] Derive solved status only from an `ACCEPTED` submission.

### 2.6 Contests and Leaderboards — SRS 3.6

- [ ] Create, publish, and manage contests with names, descriptions, schedules, problems, and scoring configuration.
- [ ] Browse contests, view details, register, participate, and view own submissions/results.
- [ ] Enforce contest schedules and participation windows.
- [ ] Implement contest states: `DRAFT`, `UPCOMING`, `ACTIVE`, `ENDED`, and `CANCELLED`, with authorized schedule-aware transitions.
- [ ] Prevent duplicate contest registration where one entry is allowed.
- [ ] Implement ICPC-style scoring for solved problems, penalty time, and incorrect attempts.
- [ ] Document the exact penalty formula, tie-breakers, and contest-specific scoring policy before implementation.
- [ ] Expose contest rankings and participant scores/solved counts.
- [ ] Update rankings near real time and handle concurrent judging results consistently.

### 2.7 Community — SRS 3.7

- [ ] Implement text-only problem comments/discussions, including owner-authorized edit/delete.
- [ ] Allow problem authors and authorized administrators to manage hints.
- [ ] Prevent hints from unintentionally exposing hidden cases or complete solutions.
- [ ] Allow solution explanations and enforce solved-status visibility on the backend.
- [ ] Enforce contest-specific solution visibility.
- [Future] Media uploads in discussions are excluded from the initial release.

### 2.8 User-Generated Challenges — SRS 3.8

- [ ] Allow users to propose challenges with problem details, constraints, samples, hidden cases, hints, and suggested difficulty.
- [x] Implement administrative review, approval/rejection, and retention of review feedback.
- [x] Publish approved challenges and keep rejected challenges and their feedback.
- [x] Preserve challenge authorship and restrict edits to the owner.
- [x] Freeze published problems; corrections require a replacement, and an authorized reviewer can archive the old problem.
- [ ] Allow authorized administrators to add test cases and hints under documented ownership policy.

### 2.9 Administration and Moderation — SRS 3.9

- [x] Define explicit least-privilege administrative permissions separate from resource ownership.
- [ ] Manage accounts; review challenges; facilitate contests; manage contest problems and platform content.
- [ ] Warn, suspend, or ban users under documented policy.
- [ ] Review reports and retain moderation history.
- [x] Authorize and audit implemented problem review and archive actions.
- [ ] Define when administrators may change user-created test cases or hints, including author permission where required.

### 2.10 Rate Limiting and Resource Protection — SRS 3.10

- [ ] Implement configurable distributed rate limits using Redis and atomic updates.
- [ ] Support user- and IP-based keys, endpoint-specific policies, authenticated/anonymous tiers, and stricter resource-intensive-operation limits.
- [ ] Protect authentication, registration, submissions, contest registration, and general API requests.
- [ ] Return HTTP 429 and appropriate retry information.
- [ ] Bound judging queue capacity and worker execution resources.

## 3. Non-Functional Requirements — SRS Section 4

### 3.1 Security — SRS 4.1

- [x] Backend authentication, session protection, CSRF, credential hashing, and request validation for implemented auth routes.
- [x] Secure-by-default session cookies (`HttpOnly`, `SameSite=Lax`, `Secure`) and security response headers.
- [ ] Complete authorization policies and resource ownership checks across domain modules.
- [ ] Establish security controls and testing for XSS, injection, secret management, and all user-controlled inputs.
- [x] Verify hidden-test and cross-user problem ownership isolation.
- [x] Secure and audit implemented problem-review administrative operations.
- [ ] Isolate untrusted judging execution as specified in SRS 3.4.
- [ ] Add authentication, registration, submission, and rate-limit-bypass security testing.

### 3.2 Performance — SRS 4.2

- [ ] Define workload assumptions and measurable API, judging, and concurrency targets.
- [ ] Benchmark and optimize database access; add indexes based on query patterns.
- [ ] Introduce caching only where measurement supports it.
- [ ] Keep long-running judging work asynchronous and off HTTP request threads.
- [ ] Load-test API response times, submission throughput, queues, workers, and Redis.

### 3.3 Reliability and Availability — SRS 4.3

- [ ] Preserve submissions across worker failure and avoid losing accepted judging jobs.
- [ ] Implement controlled retries and reconciliation for interrupted/stuck jobs.
- [ ] Make duplicate processing safe and preserve data integrity.
- [ ] Define graceful behavior and recovery for database, broker, Redis, SMTP, and worker outages.
- [ ] Add durable/retryable email delivery before recovery-email delivery guarantees are required.

### 3.4 Consistency and Concurrency — SRS 4.4

- [x] Enforce duplicate account identifiers with database uniqueness constraints.
- [x] Consume valid password-reset tokens atomically.
- [ ] Test concurrent registration races and other account-level concurrency paths.
- [ ] Preserve submission consistency under simultaneous submissions and result updates.
- [ ] Prevent duplicate contest registration under concurrent requests.
- [ ] Maintain accurate leaderboard rankings under concurrent updates.
- [ ] Apply transaction boundaries, isolation, and locking as justified by implemented domain behavior.

### 3.5 Maintainability — SRS 4.5

- [x] Establish feature-first `account`, `auth`, and `shared` package boundaries and a modular-monolith direction.
- [x] Separate auth API, application, domain, infrastructure, persistence, and security packages.
- [x] Document implementation status and architecture decisions.
- [ ] Implement remaining domain modules with explicit cross-module interfaces and ownership.
- [ ] Review module dependencies and enforce boundaries as the system grows.

### 3.6 Observability — SRS 4.6

- [ ] Add structured application logging and centralized error/exception tracking.
- [ ] Instrument API performance, judging queue depth/latency, and worker health.
- [ ] Monitor PostgreSQL and Redis health.
- [ ] Evaluate and implement distributed tracing where appropriate.
- [ ] Establish Prometheus/Grafana dashboards and operational alerts.

## 4. Architecture and Technology — SRS Section 5

### 4.1 Architecture — SRS 5.1

- [x] Keep the primary application a modular monolith and avoid premature microservices.
- [x] Keep account persistence separate from auth workflows; use feature-oriented packages.
- [ ] Implement remaining module boundaries and defined interfaces.
- [x] Build judging as an independent worker process; do not execute participant code in the application.

### 4.2 Technology Stack — SRS 5.2

- [x] Java 21, Spring Boot, Spring MVC, Spring Security, Spring Data JPA/Hibernate.
- [x] PostgreSQL, Redis, RabbitMQ dependencies and local Compose services are configured.
- [x] JUnit 5 and Mockito-based automated tests.
- [x] Docker and Docker Compose project configuration.
- [x] Maven selected and used with the Maven Wrapper.
- [ ] Implement and exercise Redis, RabbitMQ, and PostgreSQL integrations for their planned features.
- [ ] Add Testcontainers for infrastructure-dependent integration tests where appropriate.
- [ ] Select and integrate monitoring/observability tools.
- [ ] Define the Postman API collection/workflow for exercising the implemented and future endpoints.
- [ ] Establish the remaining deployment decisions and operational tooling as needed.

### 4.3 Application Modules — SRS 5.3

- [x] Account persistence (dedicated Account feature).
- [x] Identity/authentication/account security (registration, sessions, recovery; profile management excluded).
- [~] Users and profiles: profile reads/updates are implemented; progress statistics and history remain outstanding.
- [x] Problems (authoring, publication, review, persistence, and participant-visible reads; judging integration remains outstanding).
- [ ] Contests and Participation.
- [ ] Submissions.
- [ ] Judging.
- [ ] Leaderboard.
- [ ] Community.
- [ ] Administration.
- [ ] Notifications.

### 4.4 Infrastructure — SRS 5.4

- [x] PostgreSQL is configured as the primary persistent store; account and recovery tables are migrated.
- [x] Redis service and Spring configuration are present; no rate-limit/cache/leaderboard implementation exists.
- [x] RabbitMQ service, connection/template/listener configuration, versioned judging contract, durable queue, dead-letter topology, and worker consumer are implemented; broker integration tests remain outstanding.
- [x] Persist submission, attempt, and test-case result data; contests, participation, community, and notifications remain outstanding.
- [x] Define broker contracts, retry/dead-letter behavior, and idempotent processing.
- [x] Implement an independent Linux judging worker with a gVisor-configured Java sandbox; real runtime smoke verification remains outstanding.

## 5. Data Integrity and Business Rules — SRS Section 6

- [x] Prevent duplicate account usernames/emails through application checks and database constraints.
- [ ] Require submissions to reference an existing user and problem.
- [ ] Preserve original source code and associate final results with judging attempts.
- [x] Prevent publication before required problem approval.
- [x] Keep hidden test cases inaccessible to ordinary users.
- [x] Prevent unauthorized changes to another user's problem resources.
- [ ] Enforce contest participation periods.
- [ ] Prevent duplicate contest registrations where restricted.
- [ ] Calculate leaderboards according to the documented scoring policy.
- [ ] Grant solved status only after an `ACCEPTED` submission.
- [ ] Preserve an audit trail for administrative actions.
- [ ] Make duplicate message delivery safe for submission results.
- [ ] Distinguish judging infrastructure failures from incorrect participant solutions.

## 6. Testing — SRS Section 7

### Existing coverage

- [x] Application context starts successfully.
- [x] Auth integration tests cover registration, validation, uniqueness, password encoding, login by username/email, CSRF, session fixation/logout, recovery non-enumeration, token expiry/single-use, and SMTP failure.
- [x] Security configuration tests cover protected access, CSRF, session-cookie settings, and response headers.
- [x] Shared exception tests cover status and error-code behavior.
- [x] Recovery-event tests verify recipient/token redaction.
- [x] Problem API tests cover draft/review/publication/rejection/archive, owner and reviewer boundaries, validation, pagination, and hidden-case non-disclosure using H2.
- [x] PostgreSQL Testcontainers test covers problem persistence, review history, audit writes, and hidden-case non-disclosure when Docker is available.
- [x] Clean Maven verification on this feature branch: 54 tests, 0 failures, 0 errors, including 2 passing PostgreSQL Testcontainers tests.
- [x] Profile API tests verify CSRF, lazy-creation side effects, and exact maximum display-name and bio lengths.
- [x] PostgreSQL Testcontainers coverage includes profile visibility/lazy creation/validation and submission/outbox persistence.

### Outstanding test requirements

- [x] Test submission API ownership, source redaction, published-problem eligibility, and transactional outbox persistence using H2.
- [x] Test UTF-8 byte-size boundaries, output-token comparison, unsupported job schema, and stale dispatch idempotency.
- [x] Test publisher ACK/NACK behavior before marking outbox events published.
- [x] Add PostgreSQL Testcontainers coverage for submission/outbox persistence and published-problem eligibility.
- [x] Add RabbitMQ integration tests for confirmed publication, listener decoding, and unroutable delivery; retry and lease recovery are covered by judging state-service tests.
- [~] Exercise sandbox limits, cleanup, and malicious-code isolation on a Linux gVisor host; smoke tests verify compilation, verdict classification, and workspace cleanup, while explicit limit and adversarial-isolation tests remain.
- [ ] Unit-test contest scoring and tie-breaking.
- [ ] Unit-test submission state transitions and authorization decisions.
- [ ] Unit-test validation rules across all domain modules.
- [ ] Unit-test rate-limit policy calculations.
- [~] Integration-test PostgreSQL identity/administration, profile, problem, and submission/outbox persistence; RabbitMQ broker integration covers confirmed publication, listener decoding, and unroutable delivery.
- [ ] Use Testcontainers for infrastructure-dependent integrations where appropriate.
- [~] Test cross-user problem access, hidden-test exposure, and `PROBLEM_REVIEW` boundaries; malicious-code isolation and rate-limit bypass remain outstanding.
- [ ] Test concurrent submissions, leaderboard updates, duplicate messages, contest registration, and rate-limit enforcement.
- [ ] Performance-test APIs, queries, submissions, queues, workers, and Redis.

## 7. Scope Exclusions and Future Considerations — SRS Section 8

These are intentionally not initial-release checklist items:

- [Future] Additional programming languages.
- [Future] Function-based judging.
- [Future] Team-based competitions.
- [Future] AI-assisted programming and predictive code completion.
- [Future] Media uploads.
- [Future] External integrations and public APIs.
- [Future] Advanced analytics and cross-contest rating systems.
- [Future] Distributed application services.
- [Future] Advanced contest formats and scoring systems.

## 8. Development Phases — SRS Section 9

- [~] **Phase 1 — Requirements and Domain Modeling:** SRS, module boundaries, and a proposed entity/layer outline are documented; compile-ready structural contracts exist, while complete domain models, relationships, and state transitions remain outstanding.
- [~] **Phase 2 — Project Foundation:** Spring Boot, PostgreSQL configuration, Flyway, Compose, and H2 testing are present; service startup verification and infrastructure-backed tests remain.
- [x] **Phase 3 — Identity and Problem Management:** account/authentication/recovery, profile management, and the problem author/review/publication slice are implemented.
- [ ] **Phase 4 — Contest Management:** contest creation, participation, scheduling, and contest problems.
- [~] **Phase 5 — Submission Management:** Java submission creation, persistence/lifecycle, owner-scoped history/details, and outbox-based RabbitMQ dispatch are implemented; broker integration and an end-to-end accepted submission are verified, while broader resilience/performance testing remains.
- [~] **Phase 6 — Judging Infrastructure:** worker orchestration, Java compilation/execution, gVisor isolation, test evaluation, limits, retry, and verdicts are implemented; RabbitMQ integration and Linux gVisor smoke execution are verified, while deployment-grade and adversarial testing remain.
- [ ] **Phase 7 — Leaderboard and Community:** scoring, rankings, discussions, hints, solutions, and challenge review.
- [~] **Phase 8 — Security and Performance:** auth security baseline exists; rate limiting, caching, optimization, concurrency, security, and load testing remain.
- [ ] **Phase 9 — Observability and Deployment:** metrics, logging/tracing, dashboards, deployment preparation, and operational procedures.

## 9. Architecture Decision Records — SRS Section 10

- [x] Modular monolith versus microservices — ADR-0001.
- [x] Standard input/output versus function-based judging — stdin/stdout selected for the initial Java implementation; function-based judging remains future scope (ADR-0015).
- [x] Asynchronous judging architecture — ADR-0003.
- [x] RabbitMQ for submission processing — ADR-0004.
- [x] Transactional outbox and bounded retry/recovery — ADR-0014.
- [x] gVisor isolation and whitespace-token output comparison — ADR-0015.
- [x] Redis for distributed rate limiting — ADR-0005.
- [x] Isolated execution environments — gVisor (`runsc`) is selected for Linux Docker workers (ADR-0015); a real-host smoke test remains required.
- [ ] Contest scoring and tie-breaking policies — decide and document the exact formula before contest scoring implementation.
- [x] Submission retry and failure-recovery strategy — bounded retries, dispatch versions, and leases documented in ADR-0014.
- [x] PostgreSQL, Flyway, session authentication, and credential/recovery handling — ADR-0002, ADR-0006, ADR-0007, and ADR-0008.
