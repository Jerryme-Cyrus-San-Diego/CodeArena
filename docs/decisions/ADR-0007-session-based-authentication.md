# ADR-0007: Server-Managed Session Authentication

## Status
Accepted

## Context
The SRS requires protected resources, session/token invalidation, and CSRF protection but does not choose an authentication transport. CodeArena is a Spring MVC application and its browser clients use cookies.

## Decision
Use Spring Security's server-managed session model. Sessions are created only when needed, identifiers are rotated after authentication, logout invalidates the session, and CSRF protection remains enabled for state-changing requests. Session cookies are `HttpOnly`, `SameSite=Lax`, and `Secure` by default. All routes require authentication except explicitly allowlisted identity flows. The configuration is grouped with the authentication feature in `code.arena.auth.security`.

## Alternatives Considered

- **JWT bearer tokens:** avoid server-side authentication state but require token issuance, expiry, refresh, revocation, and secure client storage.
- **JWT in cookies:** retains browser cookie CSRF concerns while adding token lifecycle and revocation complexity.
- **HTTP Basic authentication:** unsuitable as the platform's user session mechanism and repeatedly sends credentials.

## Rationale

The session model aligns with the SRS's mention of session invalidation and CSRF. Server-managed sessions provide a direct logout/revocation mechanism without JWT refresh-token policies or additional dependencies.

## Consequences

- Browser clients use an opaque session identifier cookie; no JWT is issued or stored.
- State-changing requests require a CSRF token, available from the anonymous CSRF bootstrap endpoint.
- Session cookies are protected by `HttpOnly`, `SameSite=Lax`, and secure-by-default transport settings.
- Session storage is not distributed. Multiple application instances require sticky sessions or a shared session repository.
- Public routes are explicitly allowlisted. Role authorization and resource ownership policies are implemented separately by domain modules.

## References

- `docs/specs.md`, sections 3.1 and 4.1
- `docs/architecture/modules/identity.md`
- `docs/api/api-contracts.md`
