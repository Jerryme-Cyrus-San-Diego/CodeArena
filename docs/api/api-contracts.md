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

Successful password reset invalidates sessions registered by the current application instance; other instances cannot be reached until shared session storage is introduced. Profile behavior is owned by the Users module and documented below. Registration email verification, account lockout, and authentication/registration rate limits are not implemented.

## User Profile API

All profile routes require an authenticated session. A profile is lazily created on the first successful self/public read or update. A new profile uses the account username as `displayName`, an empty `bio`, and image key `default`.

| Method/path | Access | Request | Success | Failure |
|---|---|---|---|---|
| `GET /api/v1/users/me/profile` | Authenticated | None | 200, `{displayName, bio, predefinedImageKey}`; lazily creates profile | 401 anonymous |
| `PUT /api/v1/users/me/profile` | Authenticated + CSRF | `displayName`, `bio`, `predefinedImageKey` | 200, updated public profile | 400 invalid fields; 401 anonymous; 403 CSRF |
| `GET /api/v1/users/{accountId}/profile` | Authenticated | UUID path variable | 200, public profile; lazily creates it if absent | 401 anonymous; 404 account not found |
| `GET /api/v1/users/profile-images` | Authenticated | None | 200, fixed array of image keys | 401 anonymous |

Display name must be non-blank and at most 50 characters. Bio is plain text, may be empty, and is limited to 500 characters. The fixed image-key catalog is `default`, `algorithm`, `brackets`, `binary`, and `terminal`. All three profile fields are visible to authenticated users; no visibility toggle is provided. Profile responses contain no account ID, username, email, role, or credentials. Updates always target the account in `AccountPrincipal`; request data cannot select another account.

## Problem Management API

The Problems routes below are implemented. They inherit the global
authenticated-session and CSRF policies. Ownership is derived from the
authenticated `AccountPrincipal`, never from request data. Reviewer routes
require the explicit `PROBLEM_REVIEW` authority.

| Method/path | Access | Request | Success | Failure |
|---|---|---|---|---|
| `GET /api/v1/problems?page=0&size=20&difficulty=EASY` | Authenticated | Optional zero-based page, size 1–100, and `EASY`/`MEDIUM`/`HARD` filter | 200, `{items,page,size,totalElements,totalPages}` with published problems and samples/hints only | 400 invalid pagination/filter; 401 anonymous |
| `GET /api/v1/problems/{problemId}` | Authenticated | None | 200 published problem, samples and hints only | 401 anonymous; 404 missing/unpublished/archived |
| `POST /api/v1/problems` | Authenticated + CSRF | Problem content, samples, hidden cases, hints | 200 author view in `DRAFT` state | 400 invalid payload; 401 anonymous; 403 CSRF |
| `GET /api/v1/problems/mine/{problemId}` | Authenticated | None | 200 caller-owned author view, including hidden cases and review history | 401 anonymous; 404 missing/non-owned |
| `PUT /api/v1/problems/{problemId}` | Authenticated + CSRF | Replacement problem content, samples, hidden cases, hints | 200 author view | 400 invalid payload; 401 anonymous; 404 missing/non-owned; 409 not editable |
| `POST /api/v1/problems/{problemId}/submit-for-review` | Authenticated + CSRF | None | 200 author view in `PENDING_REVIEW` state | 401 anonymous; 404 missing/non-owned; 409 invalid state or missing sample/hidden case |
| `GET /api/v1/admin/problems/{problemId}` | `PROBLEM_REVIEW` | None | 200 pending problem author view, including hidden cases | 401 anonymous; 403 missing permission; 404 not pending |
| `POST /api/v1/admin/problems/{problemId}/reviews` | `PROBLEM_REVIEW` + CSRF | `{decision:"APPROVE"|"REJECT",feedback}` | 200 author view in `PUBLISHED` or `REJECTED` state | 400 invalid/rejection feedback; 401 anonymous; 403 missing permission/CSRF; 404 not pending |
| `POST /api/v1/admin/problems/{problemId}/archive` | `PROBLEM_REVIEW` + CSRF | None | 200 author view in `ARCHIVED` state | 401 anonymous; 403 missing permission/CSRF; 404 not published |

Public responses never contain `hiddenTestCases`; author/reviewer responses
include them. A rejected problem may be edited and resubmitted. Published
problems are immutable, and only published problems can be archived. Review
records are retained per decision and rejection requires nonblank feedback.

## Submission API

All submission routes require an authenticated session. `POST` also requires
CSRF. The author is always taken from `AccountPrincipal`; clients cannot pass
an author account ID. Only Java submissions to published problems are
accepted. Source must be a complete Java program with a `Main` entry class and
is limited to 131,072 UTF-8 bytes by default.

| Method/path | Access | Request | Success | Failure |
|---|---|---|---|---|
| `POST /api/v1/submissions` | Authenticated + CSRF | `{problemId,sourceCode,language:"JAVA"}` | 202, source-free queued submission summary | 400 invalid language/source; 401 anonymous; 403 CSRF; 404 missing or unpublished problem |
| `GET /api/v1/submissions?page=0&size=20` | Authenticated | Zero-based page, size 1–100 | 200, `{items,page,size,totalElements,totalPages}`; summaries omit source | 400 invalid pagination; 401 anonymous |
| `GET /api/v1/submissions/{submissionId}` | Authenticated | UUID path variable | 200, owner detail including source | 401 anonymous; 404 missing or non-owned submission |

The initial response and history include ID, problem ID, language, submitted
time, status, verdict, and available execution/memory metrics. Judging runs
asynchronously; metrics and verdict are absent until available. Participant
verdicts include accepted, wrong answer, compilation/runtime errors, and time
or memory limit exceeded. An exhausted infrastructure retry is represented as
`FAILED` / `INTERNAL_ERROR`, not a participant code error.

## Other Proposed Domain-Module Contracts

Except for the implemented Users profile, Problems, and Submissions routes
above, the following annotated controller interfaces and DTOs are compile-time
scaffolds only. They are not registered Spring MVC handlers: there are no
controller implementations, service implementations, or persistence adapters
for these modules. Paths and payloads are proposed contracts, not available
runtime endpoints or settled API requirements.

| Module | Proposed method/path | Intended operation |
|---|---|---|
| Contests | `GET /api/v1/contests` | Browse contests |
| Contests | `GET /api/v1/contests/{contestId}` | Read contest details |
| Contests | `POST /api/v1/contests` | Create a contest |
| Participation | `POST /api/v1/contests/{contestId}/registrations` | Register for a contest |
| Leaderboard | `GET /api/v1/contests/{contestId}/leaderboard` | Read contest standings |
| Community | `GET /api/v1/problems/{problemId}/comments` | Read problem comments |
| Community | `POST /api/v1/problems/{problemId}/comments` | Create a problem comment |
| Community | `GET /api/v1/problems/{problemId}/solutions` | Read visible shared solutions |
| Community | `POST /api/v1/problems/{problemId}/solutions` | Share a solution |
| Administration | `POST /api/v1/admin/moderation/actions` | Request a moderation action |
| Notifications | `GET /api/v1/notifications` | Read notifications for the caller |

Judging exposes only internal job/result DTOs and an application-service
contract; it has no participant-facing CRUD controller. Resource-specific
authorization rules, per-endpoint validation details, error mappings, and
response semantics for proposed routes remain to be defined before runtime
implementation. Profile fields and profile endpoints belong to Users, not
Identity/Auth.

### Authorization and Pagination Conventions for Future Runtime APIs

Protected controller contracts receive the authenticated `AccountPrincipal`; account IDs must not be accepted from request data when they represent the caller. Request DTOs use Jakarta Validation constraints and controller contracts apply `@Valid`. Administrative operations require a named authority rather than a broad `ADMIN` role. The defined grant names are `PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, and `MODERATION`.

Collection endpoints must use zero-based `page` (default `0`) and `size` (default `20`, maximum `100`) parameters. Sort properties must be allowlisted per endpoint. Responses must include `items`, `page`, `size`, `totalElements`, and `totalPages`. Problem browse follows this convention; remaining domain collection contracts are still scaffolds.
