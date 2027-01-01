# Users Module

## Purpose

Own user-facing profile information and later user progress views, separate from durable Account identity and authentication.

## Scope

Implemented profile fields are display name, plain-text bio, and a predefined profile-image key. Authenticated users can read their own profile, update only their own profile, and read another account's public profile. Profile statistics, solved/attempted problem summaries, submission history, and contest participation are deferred until their source modules exist.

## Responsibilities

- Lazily create profiles and manage the three implemented public fields.
- Enforce profile ownership on writes and avoid exposing account credentials or private Account attributes.
- Keep account identity and credentials in Account and session workflows in Identity/Auth.
- Add progress views only when Submissions, Problems, and Contests provide authoritative data.

## Domain Model

- `UserProfile`: account UUID primary key, display name, bio, and predefined image key.
- `ProfileImageKey`: fixed key catalog: `default`, `algorithm`, `brackets`, `binary`, and `terminal`.
- `UserProfileResponse`: public profile fields only; it does not contain username, email, role, or account ID.

## Business Rules

- Profiles are created on the first successful self-profile or public-profile read, or during an update. Creation is serialized per account with a pessimistic account-row lock and rechecks for an existing profile.
- A new profile's display name is initialized from the account username, bio is empty, and image key is `default`.
- Display names must be non-blank and at most 50 characters. Bio is plain text, may be empty, and is limited to 500 characters. Image keys must come from the fixed catalog.
- Profiles are readable by authenticated users. There is no per-profile visibility toggle in this slice. Only display name, bio, and image key are public; Account and progress data are not included.
- Only the authenticated account can update its own profile. The target account ID is derived from `AccountPrincipal`, not supplied by the update request.
- Arbitrary image uploads are outside the initial scope.

## Dependencies

- Account for account existence, username defaults, and serialization of first-profile creation.
- Identity/Auth for the authenticated account principal.
- Spring Data JPA and PostgreSQL for profile persistence; Flyway manages the schema.

## Public Interfaces

All routes require authentication:

- `GET /api/v1/users/me/profile`: read or lazily create the caller's profile.
- `PUT /api/v1/users/me/profile`: update the caller's display name, bio, and image key.
- `GET /api/v1/users/{accountId}/profile`: read or lazily create another account's public profile.
- `GET /api/v1/users/profile-images`: return the fixed image-key catalog.

## Database Design

Migration `V3__create_user_profiles.sql` creates `arena_user_profile`. `account_id` is both the primary key and a cascading foreign key to `arena_account`. The table stores a non-null display name (50 chars), bio (500 chars, empty default), and image key (24 chars, `default` default). A check constraint restricts image keys to the catalog.

## Security

- Every profile route requires an authenticated session.
- Update identity comes only from `AccountPrincipal.accountId`.
- Public profile responses expose only the three explicitly public profile fields. They never serialize Account entities.
- Profile reads require an existing account; an unknown account returns 404.

## Failure Handling

- Request validation failures return 400.
- A public profile request for an unknown account returns a `NOT_FOUND` Problem Detail.
- Database and persistence failures propagate as failures; the API does not return a success-shaped fallback.

## Testing

`UserProfileApiTests` covers H2 lazy creation and defaults, profile validation,
exact display-name/bio length boundaries, invalid updates not creating or
mutating a profile, CSRF enforcement, public projection, cross-user reads,
owner-scoped updates, unknown accounts, authentication, and catalog output.
`PostgreSqlIntegrationTests` covers the profile migration, lazy creation,
invalid updates, and a second authenticated account reading the public
projection against PostgreSQL when Docker is available.

## Implementation Status

**Profile slice implemented.** Statistics and history views remain planned until submissions, problems, and contests provide their data.
