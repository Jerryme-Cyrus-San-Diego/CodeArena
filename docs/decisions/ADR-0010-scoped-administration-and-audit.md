# ADR-0010: Scoped Administrative Permissions and Append-Only Audit Records

## Status
Accepted

## Context
The SRS requires distinct administrative capabilities and auditable actions without turning administrative access into ownership of every user's resources. The current account model has a `USER`/`ADMIN` marker, which is too coarse to authorize problem review, contest management, and moderation independently.

## Decision
Persist explicit `PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, and `MODERATION` grants per account. Load granted authorities during authentication; the account `ADMIN` marker does not implicitly grant them. Store audit records with actor, action, target type and identifier, reason, and timestamp. Make audit records Hibernate-immutable and expose a save-only repository. Provision initial grants manually until a secured grant-management workflow exists.

## Alternatives Considered

- **One broad `ROLE_ADMIN`:** simple to implement, but grants unrelated powers and violates least privilege.
- **Permissions encoded only in application configuration:** avoids grant tables but cannot safely vary authority by account or support durable auditing.
- **Audit records owned by every target module:** provides stronger typed references but duplicates cross-module concerns and complicates a uniform audit history.
- **Database trigger enforcement for append-only records:** stronger against direct SQL mutation, but introduces database-specific migration behavior and operational ownership beyond the current application persistence boundary.

## Rationale

Named permissions match the current independent administrative scopes and can grow without changing account identity. Authentication centralizes authority loading while method-level authorization remains close to protected operations. The audit schema avoids cross-module foreign keys by storing target type and identifier, and keeps actor identity referentially intact.

## Consequences

- Grant/revoke workflows and moderation use cases remain unimplemented; initial grants require controlled manual provisioning.
- Authority changes are loaded on authentication and do not update already-created session authentication objects.
- Audit writes are append-only through the exposed application repository and Hibernate mapping, but a database owner can still modify rows directly.
- Account deletion is restricted when an audit record references the account as actor.

## References

- `docs/specs.md`, sections 3.8 and 4.1
- `docs/architecture/modules/administration.md`
- `docs/database/schema.md`
