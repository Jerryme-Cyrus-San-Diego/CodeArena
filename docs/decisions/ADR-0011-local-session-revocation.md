# ADR-0011: Local Session Revocation After Password Reset

## Status
Accepted

## Context
The SRS requires session invalidation, and changing a password should prevent existing authenticated sessions from continuing to use the account. The application currently uses server-managed, in-process sessions and has no shared session store.

## Decision
Register authenticated sessions with Spring Security's local `SessionRegistry`. After the password-reset transaction commits, mark all registered sessions for that account expired. `ConcurrentSessionFilter` invalidates an expired session on its next request. Publish the revocation signal only after commit so a failed password transaction does not revoke valid sessions.

## Alternatives Considered

- **Revoke sessions inside the password transaction:** risks invalidating sessions even if the database transaction later rolls back.
- **Track an authentication version in the account row and check it on every request:** supports durable cross-instance detection but requires per-request validation or additional shared cache state.
- **Use a distributed Spring Session repository:** supports cross-instance invalidation but adds infrastructure and operational decisions not yet approved.

## Rationale

The registry uses the existing Spring Security session lifecycle without adding dependencies or changing the authentication transport. After-commit publication preserves consistency with the durable password update. The limitation is explicit: only sessions known to the current process can be expired.

## Consequences

- A reset expires all currently registered sessions for the account on the application instance that processes it.
- An expired session is rejected and invalidated when it next makes a request.
- The design is not cluster-wide. Shared session storage or a durable authentication-version check is required before horizontal scaling.
- Registry state is process-local and is lost on application restart, which also ends that process's sessions.

## References

- `docs/specs.md`, sections 3.1 and 4.1
- `docs/architecture/modules/identity.md`
- `docs/decisions/ADR-0007-session-based-authentication.md`
