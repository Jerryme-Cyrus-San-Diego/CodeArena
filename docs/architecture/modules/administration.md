# Administration Module

## Purpose

Provide explicitly authorized and auditable moderation and administrative operations.

## Scope

The planned module covers challenge review, account moderation, contest facilitation, reported-content review, platform-content management, warnings, suspension/bans, and moderation history.

## Responsibilities

- Enforce explicitly defined administrative permissions.
- Review, approve, or reject user-proposed challenges and retain review feedback.
- Manage moderation operations and preserve their audit history.
- Coordinate administrative actions with the owning domain module.

## Domain Model

Planned concepts include administrative permission, review decision, moderation action, report, and audit record. Account defines a `USER`/`ADMIN` role, but permission scopes and audit entities are not implemented.

## Business Rules

- Administrative actions require explicit permission and must be auditable.
- Administrative privileges do not imply ownership of all user resources.
- Modifications to user-created test cases and hints follow an explicit policy, including author permission where required.
- Review decisions preserve status and feedback.

## Dependencies

- Identity and Users for actor accounts and account moderation.
- Problems for challenge review.
- Contests for contest facilitation.
- Community for reported-content moderation.
- PostgreSQL for persistent review and audit records.

## Public Interfaces

`AdministrationController`, moderation DTOs, and `AdministrationService` outline a proposed moderation-action contract. The controller is an annotated interface, not a registered Spring MVC handler; no service implementation, permission policy, or audit event is implemented. Planned interfaces must not bypass the owning modules' authorization rules.

## Database Design

Report and moderation repository interfaces are persistence ports only. No JPA adapters or administration/review/audit tables exist. Audit actor, affected resource, action, timestamp, and outcome fields remain to be defined.

## Security

Administrative access must use explicit authorization and least privilege. Role assignment cannot be performed through public registration. Resource ownership remains distinct from administrative capabilities.

## Failure Handling

Unauthorized actions must be rejected at the backend. Audit persistence failures and moderation operation failures must not be reported as successful actions.

## Testing

Future tests must cover permission boundaries, role provisioning, ownership isolation, review transitions, and audit creation and failure handling.

## Implementation Status

**Scaffolded, behavior planned.** Report/moderation records, repository ports, DTOs, service contract, and proposed controller interface exist. The account role enum exists under `code.arena.account`, but administrative provisioning, authorization policies, moderation operations, and audit records are not implemented.
