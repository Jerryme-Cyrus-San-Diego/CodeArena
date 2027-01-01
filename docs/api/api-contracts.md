# API Contracts

Protected resources must not expose hidden test cases or submissions belonging to another user.

## Identity API

All paths are rooted at `/api/v1/auth`. JSON request bodies are validated. Spring Problem Details are returned for errors.

Application exceptions derived from `CodeArenaBaseException` include an `errorCode` matching the HTTP status name and a UTC `timestamp` extension. Framework-generated Problem Details also include a timestamp.

The HTTP implementation belongs to the Identity module and is organized in the `code.arena.auth.api` package. Successful responses do not expose persistence entities or credential fields.

| Method/path | Access | Request | Success | Failure |
|---|---|---|---|---|
| `GET /csrf` | Anonymous | None | 200, CSRF token JSON (`headerName`, `parameterName`, `token`); `Cache-Control: no-store` | — |
| `POST /register` | Anonymous + CSRF | `username`, `email`, `password` | 201, `{id, username}` | 400 validation; 403 CSRF; 409 duplicate username/email |
| `POST /login` | Anonymous + CSRF | `identifier`, `password` | 204, establishes session | 400 validation; 401 generic invalid credentials; 403 CSRF |
| `POST /logout` | Authenticated + CSRF | None | 204, invalidates session | 401 anonymous; 403 CSRF |
| `GET /session` | Authenticated | None | 200, `{id, username}` | 401 anonymous |
| `POST /password-recovery` | Anonymous + CSRF | `email` | 202 for every valid email shape, whether account exists or not | 400 invalid email; 403 CSRF |
| `POST /password-reset` | Anonymous + CSRF | `token`, `newPassword` | 204; consumes token and changes password | 400 invalid/expired/reused token or invalid request; 403 CSRF |

Registration requires usernames of 3–32 characters (`A-Z`, `a-z`, digits, `_`, `.`, `-`), a valid email no longer than 254 characters, and passwords of at least 12 characters and no more than 72 UTF-8 bytes. Username and email are canonicalized to lowercase.

Login accepts either canonical username or email. The session cookie is opaque and server-managed; no JWT is issued. Obtain a CSRF token from `GET /csrf` before POST requests. Password-reset links put their token in the URL fragment (`#token=...`); the client must read the fragment and send the token in the reset JSON body.

SMTP delivery is asynchronous and best-effort. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`, `PASSWORD_RESET_URL`, and optionally `PASSWORD_RESET_TOKEN_TTL`. Do not expose email delivery outcome in the recovery response.

Known and unknown account recovery requests receive the same HTTP status and response shape; request timing is not guaranteed to be equalized.

Successful password reset invalidates sessions registered by the current application instance; other instances cannot be reached until shared session storage is introduced. Profile management is not implemented; the Users scaffold only describes a proposed profile contract. Registration email verification, account lockout, and authentication/registration rate limits are also not implemented.

## Proposed Domain-Module Contracts

The following annotated controller interfaces and DTOs are compile-time scaffolds only. They are not registered Spring MVC handlers: there are no controller implementations, service implementations, or persistence adapters for these modules. Paths and payloads are proposed contracts, not available runtime endpoints or settled API requirements.

| Module | Proposed method/path | Intended operation |
|---|---|---|
| Users | `GET /api/v1/users/me/profile` | Read the authenticated user's profile |
| Users | `PUT /api/v1/users/me/profile` | Update the authenticated user's profile |
| Problems | `GET /api/v1/problems` | Browse published problems |
| Problems | `GET /api/v1/problems/{problemId}` | Read a published problem |
| Problems | `POST /api/v1/problems` | Propose a problem |
| Contests | `GET /api/v1/contests` | Browse contests |
| Contests | `GET /api/v1/contests/{contestId}` | Read contest details |
| Contests | `POST /api/v1/contests` | Create a contest |
| Participation | `POST /api/v1/contests/{contestId}/registrations` | Register for a contest |
| Submissions | `POST /api/v1/submissions` | Submit source code |
| Submissions | `GET /api/v1/submissions` | Read the caller's submission history |
| Submissions | `GET /api/v1/submissions/{submissionId}` | Read an owned submission |
| Leaderboard | `GET /api/v1/contests/{contestId}/leaderboard` | Read contest standings |
| Community | `GET /api/v1/problems/{problemId}/comments` | Read problem comments |
| Community | `POST /api/v1/problems/{problemId}/comments` | Create a problem comment |
| Community | `GET /api/v1/problems/{problemId}/solutions` | Read visible shared solutions |
| Community | `POST /api/v1/problems/{problemId}/solutions` | Share a solution |
| Administration | `POST /api/v1/admin/moderation/actions` | Request a moderation action |
| Notifications | `GET /api/v1/notifications` | Read notifications for the caller |

Judging exposes only internal job/result DTOs and an application-service contract; it has no participant-facing CRUD controller. Resource-specific authorization rules, per-endpoint validation details, error mappings, and response semantics for proposed routes remain to be defined before runtime implementation. Profile management is still excluded from the implemented authentication feature.

### Authorization and Pagination Conventions for Future Runtime APIs

Protected controller contracts receive the authenticated `AccountPrincipal`; account IDs must not be accepted from request data when they represent the caller. Request DTOs use Jakarta Validation constraints and controller contracts apply `@Valid`. Administrative operations require a named authority rather than a broad `ADMIN` role. The defined grant names are `PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, and `MODERATION`.

Collection endpoints must use zero-based `page` (default `0`) and `size` (default `20`, maximum `100`) parameters. Sort properties must be allowlisted per endpoint. Responses must include `items`, `page`, `size`, `totalElements`, and `totalPages`. The current domain controller/service interfaces are compile-time scaffolds and still return lists; update them to this convention when runtime list endpoints are implemented. No non-identity endpoint is currently available.
