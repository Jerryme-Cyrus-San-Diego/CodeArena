# Identity Module

## Purpose

Own account authentication and account security.

## Scope

The planned module includes registration, authentication, logout, recovery, account status, and identity-level authorization data. The current implementation provides only shared Spring Security defaults; identity records and account flows are not implemented.

## Responsibilities

- Validate account registration and prevent duplicate account identifiers.
- Authenticate users and manage their server-side sessions.
- Invalidate sessions on logout and account-security events.
- Supply identity information to authorization checks.
- Provide safe account-recovery behavior.

## Domain Model

Planned entities include user identity, credentials, account status, and authentication events. No identity tables or domain entities currently exist.

## Business Rules

- Requests are denied unless authenticated; no public route allowlist is currently configured.
- CSRF protection remains enabled for state-changing requests.
- A successful future authentication must rotate the session ID to prevent session fixation.
- No implicit/default account may be used as an identity source.

## Dependencies

- Spring Security for request authorization, sessions, and method security.
- Spring MVC for future identity APIs.
- PostgreSQL for future persistent account data.
- Users and Administration consume identity and authorization data.

## Public Interfaces

- `code.arena.shared.security.SecurityConfiguration` exposes the application `SecurityFilterChain`.
- No registration, login, logout, or recovery API is implemented yet.
- Method-level authorization is enabled, but role and permission names remain undecided.

## Database Design

No identity tables, relationships, constraints, or indexes exist yet.

## Security

- Authentication uses a server-managed session model, not JWT.
- Session cookies are `HttpOnly`, `SameSite=Lax`, and `Secure` by default; `SESSION_COOKIE_SECURE=false` is available for local HTTP development only.
- Spring Security retains its CSRF protection.
- Session fixation protection rotates the session identifier after authentication.
- All routes require authentication by default.
- Content Security Policy, frame denial, and strict-origin referrer policy headers are configured; Spring Security also supplies `X-Content-Type-Options: nosniff`.
- A conditional placeholder `UserDetailsService` rejects every username until a real identity store is supplied, preventing Spring Boot's generated development account.
- Password encoding, authentication endpoints, ownership checks, role policy, CORS policy, and session persistence across application instances remain future work.

## Failure Handling

- Unauthenticated requests receive HTTP 401.
- Requests without a valid CSRF token are rejected with HTTP 403.
- The unconfigured identity lookup rejects every username with `UsernameNotFoundException`; no credential fallback is provided.
- Account recovery errors must not reveal whether an account exists.

## Testing

`SecurityConfigurationTests` covers unauthenticated and authenticated requests, CSRF rejection and acceptance, required security response headers, default session-cookie flags, and the absence of an implicit default account. The application context test verifies the security configuration loads.

## Implementation Status

**In progress:** shared security defaults are implemented. Account persistence, authentication flows, recovery, and identity authorization policies remain planned.
