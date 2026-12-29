# ADR-0007: Server-Managed Session Authentication

## Status
Accepted

## Context
The SRS requires protected resources, session/token invalidation, and CSRF protection but does not choose an authentication transport. The initial application is a Spring MVC backend and has no identity store or authentication endpoints yet.

## Decision
Use Spring Security's server-managed session model as the authentication baseline. Sessions are created only when required, session identifiers are rotated after authentication, and CSRF protection remains enabled. Session cookies are `HttpOnly`, `SameSite=Lax`, and `Secure` by default. All routes require authentication until a specific public endpoint is approved.

The current configuration does not implement login, logout, account persistence, roles, or session distribution across instances. Its conditional placeholder user lookup rejects every username so Spring Boot does not create an implicit development account; the Identity module must provide the real identity store.

## Alternatives Considered

- **JWT bearer tokens:** avoid server-side authentication state but require token issuance, expiry, refresh, revocation, storage, and a deliberate CSRF policy.
- **JWT in cookies:** retains browser cookie CSRF concerns while adding token lifecycle and revocation complexity.
- **HTTP Basic authentication:** unsuitable as the platform's user session mechanism and repeatedly sends credentials.
- **Defer all security defaults:** would leave future endpoints unprotected unless each implementation remembered to add security.

## Rationale

The session choice aligns with the SRS's explicit mention of session invalidation and CSRF protection. Browser cookies are automatically attached to requests, so CSRF defenses remain enabled. Server-side sessions also provide a direct revocation model without introducing JWT refresh-token policies or a new dependency.

## Consequences

- Browser clients use an opaque session identifier cookie; no JWT is issued or stored.
- State-changing requests require a CSRF token.
- Session cookies are protected by `HttpOnly`, `SameSite=Lax`, and secure-by-default transport settings.
- The current configuration intentionally cannot authenticate real users until Identity provides an account store and login flow.
- Session state is not yet distributed. Multiple application instances will need sticky sessions or an explicitly designed shared session store.
- Cross-origin access, CORS, roles, resource ownership, and public route exceptions remain undecided or unimplemented and must be addressed before those interfaces are exposed.

## References

- `docs/specs.md`, sections 3.1 and 4.1
- `docs/architecture/modules/identity.md`
- `docs/api/api-contracts.md`
