# Identity Module

## Purpose

Own account registration, credential authentication, session lifecycle, and password recovery.

## Scope

Implemented: account registration, password/username/email validation, username/email uniqueness, login by username or email, logout, current-session identity, CSRF token bootstrap, and email-delivered password recovery. Profile management, profile images, account verification, and user statistics are excluded.

## Responsibilities

- Canonicalize usernames and email addresses and enforce their uniqueness in application and database layers.
- Encode and verify passwords without storing raw credentials.
- Authenticate accounts and establish server-managed sessions.
- Revoke the current session at logout and expire all sessions known to this application instance after a committed password reset.
- Expose the authenticated account UUID through the security principal so domain APIs do not resolve identity from caller-supplied IDs.
- Generate, persist, deliver, expire, and consume password-reset tokens.
- Coordinate registration and authentication with the Account module; expose no JPA entities in API responses.

## Domain Model

- `PasswordResetToken`: account reference, SHA-256 token hash, and creation/expiry times. Tokens are deleted atomically when consumed.

The Account module owns `Account` and `AccountRole`; Identity/Auth consumes that model for credential and session workflows.

## Business Rules

- Username length is 3–32 characters and accepts ASCII letters, digits, `_`, `.`, and `-`.
- Email length is at most 254 characters and must pass email validation.
- Password length is at least 12 characters and at most 72 UTF-8 bytes, matching BCrypt's input limit.
- Username and email comparisons are case-insensitive; canonical values are stored lowercase.
- Duplicate username or email returns HTTP 409, including races caught by named database unique constraints.
- Login accepts username or email. Authentication errors do not distinguish unknown account from incorrect password.
- Registration assigns only the regular `USER` role; clients cannot self-assign administrative access.
- The authenticated principal contains the account UUID, canonical username, and authorities loaded from explicit permission grants. Spring Security erases its temporary password-hash credential after successful authentication.
- A successful password reset expires all registered sessions for the account after the password transaction commits. Expired sessions are invalidated when they next make a request.
- Password-reset requests for syntactically valid emails always return HTTP 202, whether or not the account exists.
- Reset tokens contain 256 bits of random entropy, are stored only as SHA-256 hashes, expire after the configured TTL (default 30 minutes), and can be consumed once. Consumption is atomic.
- A successful password reset invalidates outstanding reset tokens for the account.

## Dependencies

- Spring Security for password encoding, authentication, authorization, sessions, session registry, and CSRF.
- Spring MVC and Jakarta Validation for API transport and request validation.
- Spring Data JPA and PostgreSQL for durable accounts and reset tokens.
- The Account module's entity and repository for account persistence.
- Administration's permission-grant repository for scoped authorities.
- Flyway for schema migration.
- `IdentityMailSender` as an application port; its SMTP adapter uses Spring Mail.
- A bounded in-process executor to send recovery email after the token transaction commits.

## Public Interfaces

- `GET /api/v1/auth/csrf`: anonymous CSRF-token bootstrap; response is not cacheable.
- `POST /api/v1/auth/register`: anonymous registration, returns HTTP 201 with account ID and username.
- `POST /api/v1/auth/login`: anonymous credential login, returns HTTP 204 and establishes the session.
- `POST /api/v1/auth/logout`: authenticated, CSRF-protected session invalidation; returns HTTP 204.
- `GET /api/v1/auth/session`: authenticated current account ID and username.
- `POST /api/v1/auth/password-recovery`: anonymous reset request; returns HTTP 202 without account enumeration.
- `POST /api/v1/auth/password-reset`: anonymous reset-token submission; returns HTTP 204 on success.

All state-changing endpoints require CSRF tokens. Authentication uses the existing server-managed session; JWT is not issued. The authenticated principal is `AccountPrincipal`; protected module controller contracts receive it explicitly and request DTOs are validated with `@Valid`.

## Database Design

Migration `V1__create_identity_tables.sql` creates:

- `password_reset_token`: UUID primary key; account foreign key with cascade delete; unique token hash; expiry and creation times; account index.

The Account module documents `arena_account` and its uniqueness constraints. No profile columns or profile tables are included.

## Security

- Passwords use BCrypt with strength 12; raw passwords are never persisted or returned.
- Authentication uses server-managed sessions; session fixation protection rotates the session identifier and clears the CSRF token after login.
- Session IDs and principals are registered with Spring Security. A committed password reset marks every locally registered session for that account expired; `ConcurrentSessionFilter` rejects and invalidates each session on its next request.
- Authentication authorities include `ROLE_USER` and only explicitly granted administrative permissions. The Account `ADMIN` marker does not implicitly grant every administrative capability.
- Session cookies are `HttpOnly`, `SameSite=Lax`, and `Secure` by default.
- CSRF protection is enabled for registration, login, logout, and recovery/reset POST requests.
- Recovery secrets are 256-bit random values; only their SHA-256 hashes are stored. Reset tokens are delivered in the URL fragment, not query string, reducing exposure in HTTP requests and referrers.
- Recovery email delivery is asynchronous, bounded, and scheduled after database commit. Failures and queue saturation are logged with account ID and exception type only; the endpoint keeps its generic response. The response does not confirm account existence, but the application does not guarantee timing equalization.
- SMTP host, credentials, sender, reset URL, and token TTL are environment-configurable. Configure STARTTLS and valid SMTP credentials in deployed environments.
- Public endpoints are explicitly allowlisted. All other routes require authentication.
- Session tracking is local to one application instance; a reset performed on one instance cannot revoke sessions held only by another instance. Shared session storage is required before horizontal scaling.
- Administrative grant management, resource ownership enforcement, CORS, account lockout, and endpoint rate limiting are not implemented here. The SRS rate-limiting requirement remains outstanding.

## Failure Handling

- Invalid requests return HTTP 400; duplicate identifiers return HTTP 409; invalid credentials and anonymous protected requests return HTTP 401; CSRF failures return HTTP 403.
- Unknown, expired, reused, or concurrently consumed reset tokens return the same HTTP 400 error.
- Recovery email delivery failure does not reveal account existence; the request remains HTTP 202 and the failure is logged. Delivery is best-effort: process failure or executor saturation can lose an email, so users may request another token.
- Unexpected persistence failures are not converted into duplicate-account errors.

## Testing

`IdentityApiTests` covers registration and canonicalization, response-field privacy, password hashing and byte-length validation on registration, login, and reset, username length boundaries, duplicate username/email error mapping, CSRF enforcement/bootstrap, account UUID principal, explicit authority loading, username-or-email login, session fixation, logout and password-reset session invalidation, generic invalid credentials, recovery non-enumeration, hashed/expiring/single-use tokens, unknown/expired tokens, and SMTP failure behavior. `PostgreSqlIntegrationTests` runs the Flyway migrations and duplicate-registration mapping against PostgreSQL in Testcontainers. `PasswordResetRequestedTests` verifies recovery secrets are redacted from event string representations. Other tests use the actual Flyway migrations against H2.

`SecurityConfigurationTests` covers default authentication enforcement, CSRF, response headers, secure session-cookie settings, and absence of implicit accounts.

## Implementation Status

**Implemented:** registration, authentication, session logout, local session invalidation after password reset, and password recovery. Auth code is grouped under `code.arena.auth` by API, application, domain, infrastructure, persistence, and security packages; persistent account entity/repository are under `code.arena.account`. **Partially implemented:** administrative authorities are loaded from explicit grants, but grant-management workflows and runtime domain handlers do not exist. **Planned:** profile management, verified-email onboarding, account lockout, rate limiting, durable mail outbox, and shared/distributed session storage.
