# Community Module

## Purpose

Provide text-based discussion, hints, and approved solution explanations around programming problems and contests.

## Scope

The planned module supports problem comments/discussions, author- or administrator-managed hints, solution sharing, and visibility rules. Media uploads are excluded from the initial release.

## Responsibilities

- Manage discussion/comment lifecycle and ownership.
- Manage hints without disclosing hidden test cases or complete solutions unintentionally.
- Publish and protect shared solution explanations.
- Enforce contest-specific visibility and moderation rules on the backend.

## Domain Model

Planned concepts include comment/discussion, hint, shared solution, author, and optional problem/contest association. Exact edit/delete and moderation states remain to be defined.

## Business Rules

- Users may edit or delete only their own comments, subject to platform rules.
- Only problem authors and authorized administrators manage hints.
- Users who solved a problem may access shared solutions; others may access available hints and discussions.
- Contest restrictions take precedence over general solution visibility.
- Visibility must be enforced by the backend, not only by the frontend.

## Dependencies

- Identity and Users for authenticated authorship.
- Problems and Contests for content context and visibility policy.
- Submissions for determining whether a user has solved a problem.
- Administration for reports and moderation.
- PostgreSQL for persistent community content.

## Public Interfaces

`CommunityController`, DTOs, and `CommunityService` define proposed comment and shared-solution contracts. The controller is an annotated interface, not a registered Spring MVC handler; hints remain owned by Problems. No service implementation exists.

## Database Design

Comment and solution repository interfaces are persistence ports only. No JPA adapters or content tables exist. Relations, moderation history, and visibility representation remain to be designed.

## Security

Enforce authorship, solved-status checks, contest restrictions, and administrative moderation on the backend. Do not expose hidden test cases through discussion content or error responses.

## Failure Handling

Planned behavior must distinguish missing content, invalid ownership, forbidden visibility, and moderation failures. Failed updates must not appear successful.

## Testing

Future tests must cover comment ownership, hint access, solved-user solution visibility, contest restrictions, and backend enforcement.

## Implementation Status

**Scaffolded, behavior planned.** Comment/solution domain records, repository ports, DTOs, service contract, and proposed controller interface exist. Runtime APIs, persistence, visibility checks, editing/moderation workflows, and hint management are not implemented.
