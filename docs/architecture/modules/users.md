# Users Module

## Purpose

Own user-facing profile information and user progress views, separate from the persistent Account entity and authentication workflows.

## Scope

The planned module provides profile viewing and updates, predefined profile-image selection, user statistics, solved/attempted problem summaries, submission history links, and contest participation summaries. Profile management is excluded from the current authentication implementation.

## Responsibilities

- Manage profile attributes and profile-image selection.
- Aggregate or expose user progress based on submissions, problems, and contests.
- Enforce profile ownership and field-level update rules.
- Keep durable account identifiers and role in the Account module, and credential/session workflows in Identity/Auth.

## Domain Model

Planned concepts include a user profile and profile-image selection, associated with an Account. Progress and statistics are derived from submission, problem, and contest data; their persistence strategy is not yet decided.

## Business Rules

- Users may update only their own permitted profile fields.
- A problem is solved only after an `ACCEPTED` submission.
- The predefined image collection must be selected from; arbitrary media uploads are outside the initial scope.

## Dependencies

- Account for the durable account identity.
- Identity/Auth for authentication and the current session.
- Submissions and Problems for progress and solving status.
- Contests for participation summaries.
- PostgreSQL for persistent profile data when implemented.

## Public Interfaces

No user-profile API or cross-module service is implemented. Planned interfaces include profile retrieval/update and progress views; their exact contracts remain to be designed.

## Database Design

No profile tables or columns exist. The `arena_account` schema is owned by the Account module; profile attributes and relationships will be documented before implementation.

## Security

Backend authorization must restrict profile updates to the owning user and expose only permitted public information. Credential hashes remain private to Account persistence and recovery data to Identity/Auth.

## Failure Handling

Planned endpoints must distinguish missing accounts/profiles, invalid profile updates, and unauthorized ownership access. Aggregate failures must not be reported as successful progress reads.

## Testing

Future tests must cover profile validation, ownership isolation, permitted public fields, predefined-image selection, and progress derived from accepted submissions.

## Implementation Status

**Planned.** Account persistence is implemented in `code.arena.account` and authentication in `code.arena.auth`; profile management, statistics, and profile persistence are not implemented.
