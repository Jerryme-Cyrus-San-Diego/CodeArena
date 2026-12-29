# ADR-0008: Credential and Recovery-Token Handling

## Status
Accepted

## Context
The Identity/Auth module must register accounts, securely authenticate passwords, and support account recovery without confirming whether an account exists in its response. Durable account identity and uniqueness belong to the separate Account module. Recovery delivery must not block request threads. Exact request timing equalization is not implemented.

## Decision

- Canonicalize usernames and emails to lowercase during registration; the Account module persists them with named PostgreSQL unique constraints.
- Hash passwords with Spring Security BCrypt at strength 12; accept a minimum of 12 characters and enforce BCrypt's 72-byte UTF-8 maximum.
- Generate 256-bit random reset tokens, store only SHA-256 hashes, expire tokens after a configurable TTL (default 30 minutes), and atomically consume them.
- Return the same HTTP 202 for recovery requests regardless of account existence.
- Publish a recovery event after the database transaction commits and enqueue SMTP delivery on a bounded executor. Keep SMTP behind the `IdentityMailSender` port.
- Put reset tokens in the reset URL fragment so browsers do not send them in HTTP requests or referrer headers.

## Alternatives Considered

- **Plaintext or reversible passwords:** unacceptable exposure if account storage is disclosed.
- **Fast hashes for passwords:** faster to brute-force than a work-factor password hash.
- **Store recovery tokens in plaintext:** increases impact of database disclosure.
- **Synchronous SMTP:** blocks request threads and adds mail-server latency to recovery requests.
- **Transactional email outbox:** durable retries and delivery guarantees, but requires additional schema, worker lifecycle, retry policy, and protection for token-bearing email payloads.
- **RabbitMQ email dispatch:** reuses infrastructure but expands the current judging-oriented broker contract and still requires a durable token-bearing message design.

## Rationale

BCrypt is supplied by Spring Security and avoids another password-hashing dependency. Its 72-byte input limit is enforced before encoding to prevent silent truncation collisions. High-entropy reset tokens can be stored as fast SHA-256 hashes because brute-force search is infeasible at 256 bits. The asynchronous after-commit sender removes SMTP latency from HTTP requests. Recovery responses are identical for known and unknown accounts, but database work can still create a timing difference; exact timing equalization is not provided.

## Consequences

- Password hashing cost must be revisited using deployment benchmarks as capacity grows.
- SMTP configuration and credentials are deployment requirements; STARTTLS and authentication are enabled by default.
- Mail delivery is best-effort, not durable. Process failure or executor saturation can lose a reset email; failures are logged without token or email content, and a user can request another.
- A durable transactional outbox should be introduced before requiring guaranteed delivery or operating multiple mail-dispatching application instances.
- Email verification, password policy changes, lockout, and authentication/registration rate limiting remain separate work.

## References

- `docs/specs.md`, sections 3.1, 4.1, and 7
- `docs/architecture/modules/identity.md`
- `docs/api/api-contracts.md`
