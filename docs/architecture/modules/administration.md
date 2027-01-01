# Administration Module

## Purpose

Provide explicitly authorized and auditable moderation and administrative operations.

## Scope

The module defines scoped administrative permission grants and append-only audit-record persistence. Runtime grant management and moderation operations remain planned; the broader target includes challenge review, account moderation, contest facilitation, reported-content review, platform-content management, warnings, suspension/bans, and moderation history.

## Responsibilities

- Define and persist explicit administrative permissions and expose them as authentication authorities.
- Persist immutable audit records for administrative actions.
- Review, approve, or reject user-proposed challenges and retain review feedback.
- Manage moderation operations and preserve their audit history.
- Coordinate administrative actions with the owning domain module.

## Domain Model

Implemented concepts are `AdminPermission` (`PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, `MODERATION`), `AdminPermissionGrant`, and immutable `AuditRecord`. The moderation action and report contracts remain scaffolds. Account defines a `USER`/`ADMIN` marker, but that role alone does not provide a scoped permission.

## Business Rules

- Administrative actions require explicit permission and must be auditable.
- Granting one permission does not grant the other administrative capabilities.
- Audit records capture actor, action, target type and identifier, reason, and occurrence time. The application persistence interface supports insertion only; Hibernate treats records as immutable.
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

`AdministrationController`, moderation DTOs, and `AdministrationService` outline a proposed moderation-action contract. The controller is an annotated interface, not a registered Spring MVC handler. Its proposed action requires `MODERATION`, accepts the authenticated `AccountPrincipal`, and validates its request. No service implementation, grant-management API, or moderation action is available.

## Database Design

Migration `V2__create_administration_security_tables.sql` creates `arena_admin_permission` and `arena_audit_record`. Permission grants have a unique `(account_id, permission)` constraint and a permission check constraint. Audit records reference their actor with delete restriction and have actor/time and target/time indexes. No report/moderation JPA adapters or review tables exist.

## Security

Administrative access must use explicit authorization and least privilege. Authentication loads only persisted scoped grants; the account `ADMIN` marker is not mapped to a broad `ROLE_ADMIN` authority. The first grants are provisioned manually in the database. Public registration cannot grant permissions. Resource ownership remains distinct from administrative capabilities.

## Failure Handling

Unauthorized actions must be rejected at the backend. Audit persistence failures and moderation operation failures must not be reported as successful actions.

## Testing

Tests cover explicit permission loading, role-only denial, method-level authorization, and audit persistence against H2 and PostgreSQL. Future tests must cover grant administration, ownership isolation, review transitions, and audit failure handling.

## Implementation Status

**Partially implemented.** Scoped grant and immutable audit-record entities, migrations, repositories, authentication-authority loading, and a protected moderation controller contract exist. Grant provisioning is manual; the moderation controller has no runtime implementation, and report/review workflows and audit-writing use cases remain planned.
