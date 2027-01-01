# Proposed Domain Entity and Layer Outline

## Status

**Mixed status.** Entries marked implemented reflect the current code; remaining entries are proposed concepts mapped from `docs/specs.md` and module documentation, not new requirements. Fields or policies labeled **TBD** must be resolved before implementation. Do not mark a proposed concept implemented merely because it is listed here.

Compile-ready structural contracts remain for planned modules. Problems is a runtime vertical slice with migration V4. Submissions and Judging now have Java-only runtime APIs, persistence through migration V5, RabbitMQ dispatch, and a separate gVisor-backed worker; external broker/PostgreSQL and Linux gVisor verification remain outstanding.

## Package and Layer Convention

Use feature-first packages under `code.arena` and keep each feature's transport, application, domain, and persistence concerns together:

```text
<feature>/
  api/                 # HTTP controllers
  api/dto/             # validated request and response contracts
  application/         # use cases and application services
  domain/              # entities, value objects, enums, domain rules
  persistence/         # repository ports and persistence adapters
```

Infrastructure adapters may be added inside a feature when needed. `shared` remains for genuinely cross-cutting concerns, not domain models.

Create repositories for aggregate roots and persistence needs, not automatically for every child entity. Expose DTOs and controllers only for specified external use cases. Internal entities such as judging attempts or test-case results should not get public CRUD endpoints by default. Do not create empty success-shaped controllers or invent CRUD behavior to fill out a layer.

## Entity Outline

### Account — implemented

**Owner:** `account`
**Current code:** `Account`, `AccountRole`, `AccountRepository`
**Known properties:** UUID, username, email, password hash, role, creation time.
**Rules:** username/email uniqueness; public registration assigns `USER`; never return persistence credentials in API responses.
**Relations:** one account can own profiles, submissions, contest registrations, community content, and audit actions as those features are implemented. The exact multiplicities and deletion policy for future relations are TBD.

### User Profile — implemented profile slice

**Owner:** `users`
**Properties:** account UUID (primary key and cascading Account foreign key), display name, plain-text bio, and selected predefined image key.
**Image catalog:** `default`, `algorithm`, `brackets`, `binary`, `terminal`.
**Rules:** lazy creation on the first profile read or update; display name defaults to account username, bio to empty, and image key to `default`. Authenticated users can read display name, bio, and image key. Only the account owner can update. Account identity, credentials, email, and role are not present in public profile responses.
**Derived views:** statistics, solved/attempted problem summaries, submission history, and contest participation remain planned; these may be projections rather than stored profile columns.

### Problem — implemented

**Owner:** `problems`
**Known properties:** title, description, input/output formats, constraints, examples, difficulty, supported language, time/memory limits, author, publication status.
**Rules/states:** `DRAFT → PENDING_REVIEW → PUBLISHED/REJECTED`; authors may edit drafts/rejected problems and resubmit; published problems are immutable and may be archived by `PROBLEM_REVIEW` administrators. Corrections require a replacement problem.
**Persistence:** JPA `Problem`, `ProblemRepository`, and `arena_problem` from V4; author Account FK and publication/difficulty browse index.

### Problem Test Case — implemented

**Owner:** `problems`; worker access mediated through `judging`
**Known properties:** input, expected output, hidden/sample classification, association to a problem.
**Rules:** hidden contents never reach ordinary participants or logs/errors; trusted worker application code receives the configured test data.
**Persistence:** `ProblemTestCase` and `arena_problem_test_case`, with explicit `SAMPLE`/`HIDDEN` visibility and stable per-visibility ordering. Judging compares output tokens after splitting on whitespace.

### Hint — implemented

**Owner:** `problems`
**Known properties:** hint content and associated problem; author/administrator manages hints.
**Persistence:** ordered `Hint` rows in `arena_problem_hint`; hints are included in published problem responses. Hint history and release scheduling are not implemented.

### Problem Review — implemented

**Owner:** `problems` with decisions authorized by `administration`
**Known requirements:** review state, approval/rejection, feedback retained for rejected user-generated challenges.
**Persistence:** separate `ProblemReview` row per review round with reviewer, decision, feedback, and timestamp. Each review/archive action also writes an Administration audit record. Reviewer/archive actions require `PROBLEM_REVIEW`.

### Submission — implemented Java slice

**Owner:** `submissions`
**Known properties:** unique identifier, author, published problem, immutable source code, language (`JAVA` only), submitted timestamp, status, final verdict, execution metrics/history, dispatch version, worker lease.
**States:** `SUBMITTED`, `QUEUED`, `COMPILING`, `JUDGING`, `COMPLETED`, `FAILED`.
**Verdicts:** `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, `RUNTIME_ERROR`, `INTERNAL_ERROR`.
**Rules:** source is limited to 131,072 UTF-8 bytes by default; initial state is `QUEUED`; prior submissions are immutable; completed submissions have participant verdicts; exhausted infrastructure retries produce `FAILED` / `INTERNAL_ERROR`.
**Persistence:** JPA `Submission` in `arena_submission`; Account and Problem deletions are restricted while submissions exist. A transactionally inserted `JudgingOutboxEvent` is unique per submission/dispatch version.
**Public interface:** `POST /api/v1/submissions`, owner-scoped paginated `GET /api/v1/submissions`, and source-bearing owner detail `GET /api/v1/submissions/{id}`.

### Judging Attempt — implemented

**Owner:** `judging`
**Known properties:** associated submission, positive attempt number/status, and start/completion timestamps.
**Rules:** max three attempts by default; active leases are renewed; expired work is requeued with a new dispatch version until the retry limit; duplicate/stale jobs are no-ops.
**Persistence:** `JudgingAttempt` in `arena_judging_attempt`; attempt number unique per submission. Job metadata is schema-versioned.

### Test Case Result — implemented

**Owner:** `judging`
**Known properties:** attempt, test-case reference, outcome/verdict, execution time and memory when available.
**Security:** participant-facing response must not reveal hidden case input or expected output.
**Persistence:** `TestCaseResult` in `arena_test_case_result`; unique per attempt/test case and references the retained Problem test case. Results are internal and are not exposed by submission endpoints.

### Contest — planned

**Owner:** `contests`
**Known properties:** name, description, start/end times, configured problems, scoring rules.
**States:** `DRAFT`, `UPCOMING`, `ACTIVE`, `ENDED`, `CANCELLED`.
**Rules:** schedule-aware authorized transitions and participation window enforcement.
**TBD:** timezone policy, pause/reschedule behavior, publication fields, and exact transition table.

### Contest Problem — planned association

**Owner:** `contests`
**Known properties:** contest-to-problem association and contest-specific configuration.
**TBD:** ordering, per-problem score/limits, visibility, and whether problem snapshots are required.

### Contest Registration / Participation — planned

**Owner:** `participation` (SRS module) or `contests` (boundary TBD)
**Known properties:** account, contest, registration time/status.
**Rule:** prevent duplicate entries where a contest restricts a user to one registration.
**TBD:** registration lifecycle, eligibility, cancellation, and unique-key policy.

### Leaderboard Standing — planned projection

**Owner:** `leaderboard`
**Known properties:** contest, participant, solved count, score/penalty, ranking/tie-break data.
**Rules:** follow contest scoring policy; near-real-time updates and concurrency-safe recalculation.
**TBD:** exact ICPC penalty formula and tie-breakers. Treat standings as derived data until persistence/cache policy is decided; Redis is not the source of truth.

### Comment / Discussion — planned

**Owner:** `community`
**Known properties:** author, text, problem association, timestamps.
**Rules:** text-only initial scope; users edit/delete their own comments subject to platform policy.
**TBD:** moderation state, edit history, deletion policy, and contest association.

### Shared Solution — planned

**Owner:** `community`
**Known properties:** author, explanation/solution content, associated problem and optional contest context.
**Rules:** solved users may see solutions; unsolved users may access permitted hints/discussions; contest restrictions override general visibility.
**TBD:** publication/moderation lifecycle and whether source code or text-only explanations are stored.

### User-Generated Challenge

**Owner:** `problems`; model as a Problem with author/review lifecycle unless domain modeling supports a distinct aggregate.
**Known properties:** problem statement fields, sample and hidden cases, optional hints, suggested difficulty, author, review status/feedback.
**Rules:** preserve authorship; restrict edits to owner/authorized reviewers; approved challenges become public.
**TBD:** whether challenge submission has a distinct entity from Problem and how published revisions are reviewed.

### Report — planned concept

**Owner:** `administration`
**Known requirements:** review reported content.
**TBD:** reporter, target resource, reason/category, status, resolution, and privacy/retention rules.

### Moderation Action / Audit Record — planned

**Owner:** `administration`
**Known requirements:** actions authorized and auditable; preserve acting administrator and affected resource; warn, suspend, or ban accounts.
**TBD:** action types, immutable audit schema, before/after data policy, target reference representation, and retention.

### Notification — planned

**Owner:** `notifications`
**Known scope:** user-facing system notifications; judging result notifications are identified in infrastructure requirements.
**TBD:** event types, delivery channels, persistence/read state, retries, and notification preferences.

## Layer Ownership Outline

| Feature | Candidate aggregate/repository roots | Candidate service/use-case responsibilities | Candidate controller/DTO boundary |
|---|---|---|---|
| `account` | Account (already implemented) | Account persistence used by registration/auth; no independent CRUD service is specified | No independent Account CRUD API is specified |
| `auth` | Password reset token (already implemented) | Registration, login/session, logout, recovery/reset | Existing auth DTOs and `/api/v1/auth/*` endpoints |
| `users` | UserProfile, if independently persisted | Profile read/update and derived progress queries | Profile and progress request/response DTOs; exact routes TBD |
| `problems` | Problem; child test cases and hints; retained ProblemReview records | Discovery, authoring, visibility, review, and archive | Implemented participant/author/reviewer DTOs and `/api/v1/problems` plus `/api/v1/admin/problems` routes |
| `contests` | Contest, ContestProblem; registrations may belong to `participation` | Contest lifecycle, schedules, configuration | Contest read/admin DTOs and explicit contest operations; routes TBD |
| `participation` | ContestRegistration | Register/cancel and eligibility checks | Participant DTOs and registration endpoints; lifecycle TBD |
| `submissions` | Submission | Create immutable attempts, retrieve owned history/details, coordinate outbox dispatch | Implemented submission request/summary/detail DTOs and `/api/v1/submissions` routes |
| `judging` | JudgingAttempt and TestCaseResult | Versioned job claim, worker execution, retries/recovery, verdict calculation | Internal RabbitMQ DTOs/listener and `JavaSandbox` port; no participant CRUD controller |
| `leaderboard` | Derived Standing only if a persistence strategy is selected | Recalculate/project contest ranking | Contest standings response DTO and read endpoint |
| `community` | Comment and SharedSolution | Content lifecycle and backend visibility checks | Comment/hint/solution DTOs and routes with ownership/visibility enforcement |
| `administration` | Report, ModerationAction/AuditRecord | Review, moderation, audit | Permission-protected administrative DTOs/routes |
| `notifications` | Notification | Create, deliver, retry, mark read | User-facing notification DTOs/routes only after delivery policy is decided |

## Implementation Guardrails

- Reuse the implemented `account` and `auth` features; do not duplicate Account entities or auth configuration.
- Keep `docs/specs.md` authoritative. This outline records explicit facts separately from TBD design.
- Define relationships and state transitions before creating JPA mappings and migrations.
- Use one repository per aggregate root unless a child needs independent query/persistence behavior.
- Use request/response DTOs at HTTP boundaries; never serialize JPA entities.
- Services implement specified use cases and enforce invariants; controllers remain transport adapters.
- Do not add CRUD endpoints for internal/derived entities solely to fill a layer.
- Keep untrusted code execution exclusively in the separate Linux judging worker; require a real gVisor smoke test before production.
