# API Contracts

Protected resources must not expose hidden test cases or submissions belonging to another user.

## Identity API

All paths are rooted at `/api/v1/auth`. JSON request bodies are validated. Spring Problem Details are returned for errors.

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

Profile endpoints, registration email verification, account lockout, and authentication/registration rate limits are not implemented.
