# Problems Module

## Purpose

Own programming-problem authoring, review, publication, discovery, and the
problem-scoped samples, hidden test cases, and hints.

## Scope and Responsibilities

- Create and edit an author's draft or rejected problem.
- Submit an eligible problem for review and retain each review decision.
- Allow users to browse and read published problems, with optional difficulty
  filtering and bounded pagination.
- Return samples and hints to participants while keeping hidden case contents
  out of participant-facing responses.
- Allow only holders of `PROBLEM_REVIEW` to inspect pending proposals, approve
  or reject them, and archive published problems.
- Persist an audit record for each administrative review decision and archive.

Submission history, solved status, judging execution, contest configuration,
and challenge discussions belong to other modules and are not implemented here.

## Domain Model

- `Problem`: UUID, author account ID, title, description, input/output format,
  constraints, difficulty, Java language, time/memory limits, and publication
  status.
- `ProblemPublicationStatus`: `DRAFT`, `PENDING_REVIEW`, `PUBLISHED`,
  `REJECTED`, and `ARCHIVED`.
- `ProblemDifficulty`: `EASY`, `MEDIUM`, and `HARD`.
- `ProblemTestCase`: ordered input/expected-output pair tagged `SAMPLE` or
  `HIDDEN`.
- `Hint`: ordered text associated with a problem.
- `ProblemReview`: immutable-per-decision reviewer, `APPROVE`/`REJECT`
  decision, feedback, and creation timestamp.

Test cases and hints are child records of a problem. Review records preserve
multiple rounds rather than overwriting prior decisions.

## Business Rules

- Authors may edit only their own `DRAFT` and `REJECTED` problems.
- A problem needs at least one sample and one hidden case before review.
- The allowed transitions are `DRAFT → PENDING_REVIEW`,
  `REJECTED → PENDING_REVIEW`, and `PENDING_REVIEW → PUBLISHED/REJECTED`.
- Rejection requires nonblank feedback. Every review round gets a distinct
  review record. Published problems cannot be edited; corrections require a
  replacement problem. Only a published problem can be archived.
- Public browse/detail returns published problems only and includes sample
  cases and hints, never hidden cases. The author and authorized reviewer
  representations can include both sample and hidden cases.
- Page is zero-based; page size defaults to 20 and is limited to 1–100.
- Review/archive state changes lock the problem row. Their audit writes and
  review records are committed in the same transaction as the state change.
- Time and memory limits must be positive. The initial supported language is
  Java.

## Dependencies and Public Interfaces

The module uses Account persistence to verify authors and resolve audit actors,
Administration's audit repository for review/archive records, Spring Security
for `PROBLEM_REVIEW` authorization, PostgreSQL through JPA/Flyway, and shared
Problem Details exceptions.

Runtime HTTP interfaces are implemented by `ProblemRestController` and
`ProblemReviewRestController`. `ProblemService` exposes browse, published
detail, draft creation/update/read, submit-for-review, reviewer detail/review,
and archive use cases. DTOs separate public problem responses from
author/reviewer responses. No hidden-case judging interface or submission
attempt integration exists yet.

## Database Design

Migration `V4__create_problem_management_tables.sql` creates:

- `arena_problem`, with an author FK, constrained difficulty/language/limits/
  status, and a publication/difficulty/title index.
- `arena_problem_test_case`, with a cascading problem FK, visibility and
  ordering constraints, and a per-problem/visibility/order unique key.
- `arena_problem_hint`, with a cascading problem FK and ordered unique key.
- `arena_problem_review`, with a cascading problem FK, restricted reviewer
  Account FK, constrained decision, and problem/time index.

The review table keeps each review round. Audit rows are stored in the
Administration-owned `arena_audit_record`.

## Security

All application endpoints require authentication under the global security
policy. Author operations derive account identity from `AccountPrincipal` and
scope lookups by both problem and author; a non-owner receives not-found
behavior. Reviewer operations require the named `PROBLEM_REVIEW` authority.
Public problem responses are explicitly projected from sample cases only;
hidden content is not serialized. Published problems are immutable through
author endpoints.

## Failure Handling

Missing, unpublished, archived, or non-owned problems return not found. Invalid
payloads and difficulty values return bad request. Invalid state changes,
including edits to published problems or review of non-pending problems, return
conflict. Rejection without feedback is invalid. Database failures propagate
as server errors; review/audit changes roll back together.

## Testing

`ProblemApiTests` covers authoring and publication, hidden-case isolation,
review and archive permissions, rejection/resubmission history, immutability,
invalid rejection feedback and null decisions, duplicate submission, invalid
resource limits, empty hidden-case lists, pagination boundaries, and anonymous
access. PostgreSQL Testcontainers coverage verifies migration/persistence and a
create-review-publish flow, including hidden-case non-disclosure and audit
persistence when Docker is available.

## Implementation Status

**Implemented, with judging and attempt integration still planned.** Runtime
controllers, service behavior, JPA mappings, migration, ownership and reviewer
authorization, audit writes, and focused H2/PostgreSQL test coverage are
implemented. Hidden cases are not yet exposed to a judging worker because the
Judging module remains planned.
