# ADR-0012: Problem Lifecycle, Review History, and Test-Case Visibility

## Status
Accepted

## Context

Problem authoring needs a moderation workflow that preserves review feedback
without exposing hidden test inputs/outputs to participants. Published content
also needs stable semantics so accepted submissions and future judging are not
silently changed by an author edit. The initial workflow must support authors
correcting rejected drafts and reviewers auditing administrative decisions.

## Decision

- Use `DRAFT → PENDING_REVIEW → PUBLISHED/REJECTED`; authors can edit drafts and
  rejected problems and resubmit them.
- Freeze published problems. Corrections require a replacement problem; a
  `PROBLEM_REVIEW` administrator can archive the old published problem.
- Store each review round as a separate review record with reviewer, decision,
  feedback, and timestamp. Record review/archive actions in the existing
  Administration audit table in the same transaction.
- Store sample and hidden cases in one model with an explicit visibility.
  Participant-facing published responses project samples only. Authors may
  manage cases before publication; authorized reviewers may inspect pending
  hidden cases.
- Require at least one sample and one hidden case before review. Rejection
  requires nonblank feedback.

## Alternatives Considered

- **Edit published records in place:** simpler authoring, but changes the
  problem content attached to existing/future submissions without a version
  boundary. Rejected.
- **Keep only the latest review fields on Problem:** less storage, but loses
  earlier decisions when a rejected problem is resubmitted. Rejected.
- **Use separate sample and hidden-case entity types:** gives different
  schemas, but duplicates ordering and input/output persistence. A shared
  entity with explicit visibility is simpler and keeps disclosure decisions at
  response projection boundaries.
- **Return hidden tests to all authenticated users:** would make the platform's
  hidden-test evaluation ineffective. Rejected.

## Rationale

The workflow keeps author iteration possible while making publication
immutable, preserves review history, and provides an explicit serialization
boundary for hidden test cases. The reviewer permission reuses the existing
least-privilege Administration model rather than introducing a broad admin
role.

## Consequences

- Replacements create a new problem identity; there is no version lineage or
  automatic transfer of submissions.
- Review history and audit rows consume additional storage and are retained.
- Hidden cases are protected at HTTP response projections, but encryption,
  dedicated judging-worker access, and worker-side isolation are not yet
  implemented.
- Review/archive state changes require row locking and transactional review
  plus audit writes.
- Published responses can expose samples and hints, but the platform has no
  staged hint-release policy.

## References

- [`specs.md`, Section 3.2](../specs.md)
- [Problems module](../architecture/modules/problems.md)
- [Problem API contracts](../api/api-contracts.md)
