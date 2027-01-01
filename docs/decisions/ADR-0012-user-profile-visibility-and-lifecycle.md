# ADR-0012: User Profile Visibility and Lazy Lifecycle

## Status
Accepted

## Context
The SRS requires users to manage profiles and the product needs users to view one another. The profile scaffold had no settled field, privacy, or creation policy, and Account identity must remain separate from user-facing profile data.

## Decision
Store only `displayName`, plain-text `bio`, and a key from the fixed profile-image catalog (`default`, `algorithm`, `brackets`, `binary`, `terminal`) in the initial profile aggregate. Profiles are created on the first successful self-profile/public-profile read or update. Initialize display name from the account username, bio as empty, and image key as `default`. All profile routes require authentication. All three profile fields are visible to authenticated users; email, username, role, credentials, and progress are not included in profile responses. Only the authenticated owner may update a profile, with identity derived from `AccountPrincipal`.

## Alternatives Considered

- **Self-only profiles:** maximizes privacy but prevents the platform's users from viewing one another's profile.
- **Configurable public/private profile setting:** gives users control but adds product behavior, stored state, and a visibility-update contract not required for this initial slice.
- **Create a profile during registration:** makes profile data part of Identity's transaction and couples profile lifecycle to account onboarding.
- **Store progress in the profile row:** duplicates data owned by Problems, Submissions, and Contests.

## Rationale

Authenticated public reads support the community and competitive-programming experience while exposing only the expressly selected profile fields. A separate public projection prevents accidental Account data disclosure. Lazy creation keeps profile concerns out of registration and prepares for future modules. The fixed key catalog avoids arbitrary uploads and keeps client assets addressable by stable identifiers.

## Consequences

- Every authenticated account has a profile after first profile access, but profiles are not created at registration.
- Profiles are public to authenticated users by default; there is no per-user privacy toggle in this slice.
- Profile API responses do not include account IDs or usernames; the public route uses account UUID only as a lookup path.
- Public profile reads can create the profile for an existing account.
- The catalog is server-owned; clients must map its stable keys to predefined assets.
- Statistics and history remain derived views to be added after source modules are implemented.

## References

- `docs/specs.md`, sections 1, 2.1, and 3.1
- `docs/architecture/modules/users.md`
- `docs/api/api-contracts.md`
- `docs/database/schema.md`
