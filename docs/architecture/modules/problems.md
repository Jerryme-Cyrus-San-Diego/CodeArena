# Problems Module

## Purpose

Own programming problem content, publication lifecycle, and problem-scoped test-case metadata.

## Scope

The planned module covers problem discovery and details; title, statement, input/output format, constraints, examples, difficulty, supported language, execution limits, author, hints, and publication status; and review of community-proposed problems.

## Responsibilities

- Manage problem drafts and publication lifecycle.
- Expose published problem information and supported discovery filters.
- Manage sample and hidden test cases without leaking hidden content.
- Support authorized review and feedback for community-created problems.
- Provide judging with problem configuration and test-case access through a controlled interface.

## Domain Model

Planned concepts include `Problem`, `TestCase`, difficulty, and problem publication/review status. The specified problem states are draft, pending review, published, rejected, and archived. Exact field types and review-feedback model remain to be designed.

## Business Rules

- Only authorized personnel may approve or reject community-created problems.
- A problem must complete required approval before public availability.
- Hidden test cases must not be returned to ordinary participants or exposed through errors.
- Changes to published problems follow an authorization and review policy.
- A user's solved status requires an `ACCEPTED` submission.

## Dependencies

- Administration for review and moderation decisions.
- Submissions for attempt and solving status.
- Community for problem discussions and hints.
- Judging for controlled test-case access.
- PostgreSQL for authoritative problem and test-case records.

## Public Interfaces

No problem API or service is implemented. Planned interfaces include published-problem discovery/details and controlled authoring/review operations. Judging access to hidden cases must remain separate from participant-facing responses.

## Database Design

No problem or test-case tables exist. Table structure, constraints, indexes, and secret-data access boundaries are pending domain design.

## Security

Enforce author ownership and administrative review permissions on the backend. Hidden test cases must be inaccessible to participants, including through serialization, logs, and error responses.

## Failure Handling

Planned behavior must distinguish missing/unpublished problems, invalid state transitions, failed review actions, and unauthorized access. Judging infrastructure failures must not be represented as participant verdicts.

## Testing

Future tests must cover problem lifecycle transitions, review authorization, owner-only edits, published visibility, and hidden-test-case non-disclosure.

## Implementation Status

**Planned.** No problem, test-case, review, or problem API implementation exists.
