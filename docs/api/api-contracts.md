# API Contracts

No domain API endpoints are implemented yet. Future endpoints must define request validation, authorization, response shapes, status codes, and rate-limit behavior.

Protected resources must not expose hidden test cases or submissions belonging to another user.

## Current Security Defaults

- Every route requires an authenticated principal; there are no public API routes or login endpoints yet.
- Unauthenticated requests receive HTTP 401.
- CSRF protection applies to state-changing requests; a missing or invalid token receives HTTP 403.
- Authentication is planned around a server-side session cookie, not JWT. No session-issuing endpoint is implemented.
- Future public routes and authentication endpoints must be explicitly documented and narrowly allowlisted.
