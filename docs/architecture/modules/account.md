# Account Module

## Purpose

Own the persistent account entity and its identity attributes independently of authentication flows and user-facing profile management.

## Scope

The implemented module contains the account entity, `USER`/`ADMIN` role, and account repository. It does not provide standalone account-management APIs. Authentication uses this model to register and look up credentials; profile management belongs to the planned Users module. Scoped administrative permissions are owned by Administration and are not implied by the account role.

## Responsibilities

- Define the durable account identity and role model.
- Provide repository operations used by application features.
- Preserve account-level uniqueness constraints and the account relationship used by password recovery.
- Keep profile preferences, statistics, and public profile APIs outside the account persistence model.

## Domain Model

- `Account`: UUID, canonical username, canonical email, BCrypt password hash, role, and creation time.
- `AccountRole`: `USER` or `ADMIN`.

`Account` is a JPA entity in `code.arena.account.domain`; `AccountRepository` is in `code.arena.account.persistence`.

## Business Rules

- Username and email are unique and stored in canonical lowercase form by the registration flow.
- Public registration assigns only `USER`.
- `ADMIN` is an account classification, not a blanket authorization grant. Backend administrative capabilities require explicit scoped grants owned by Administration.
- Password hashes are persisted; raw credentials are never stored.
- Account deletion cascades to associated password-reset tokens.
- Profile fields and statistics are not part of this entity.

## Dependencies

- Authentication depends on Account for registration, credential lookup, and password updates.
- Password recovery references Account from the Auth module.
- PostgreSQL is the authoritative store; Flyway manages schema creation.

## Public Interfaces

`AccountRepository` exposes persistence operations to application code. No account CRUD HTTP API or independent account-management service is implemented.

## Database Design

`arena_account` stores the entity with UUID primary key, unique username/email, password hash, role constraint, and creation timestamp. The schema migration currently creates the account and auth recovery tables together; they are documented by their owning modules.

## Security

Account records contain credential hashes and are not exposed directly from APIs. Public responses use dedicated response records. Administrative role assignment is not available through public registration. Account role alone does not confer the authority to review problems, manage contests, or moderate content.

## Failure Handling

Account-identifier uniqueness is enforced by database constraints and translated by the registration flow to a conflict response. Unexpected persistence errors remain visible as failures rather than being reported as duplicate accounts.

## Testing

Auth integration tests verify canonical account persistence, uniqueness, role assignment, encoded passwords, non-disclosure of account fields, and account relationships to reset tokens.

## Implementation Status

**Implemented:** account entity, role, repository, and Flyway table. **Planned:** account management APIs and user profile behavior, which belong to separate feature boundaries.
