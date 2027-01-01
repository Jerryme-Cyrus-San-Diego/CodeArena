# Database Schema

The primary database is PostgreSQL. Schema migrations are managed with Flyway.

## Implemented Identity Tables

Account persistence is owned by the Account module (`code.arena.account.domain` and `code.arena.account.persistence`); password-reset persistence is owned by Identity/Auth (`code.arena.auth`). Profile data is deliberately not part of this schema.

`V1__create_identity_tables.sql` creates:

### `arena_account`

| Column | Type | Rules |
|---|---|---|
| `id` | UUID | Primary key |
| `username` | varchar(32) | Required; unique |
| `email` | varchar(254) | Required; unique |
| `password_hash` | varchar(60) | Required BCrypt hash |
| `role` | varchar(16) | Required; defaults to `USER`, check-constrained to `USER`/`ADMIN` |
| `created_at` | timestamptz | Required |

### `password_reset_token`

| Column | Type | Rules |
|---|---|---|
| `id` | UUID | Primary key |
| `account_id` | UUID | Required FK to `arena_account`, cascade delete |
| `token_hash` | varchar(64) | Required; unique SHA-256 digest |
| `expires_at` | timestamptz | Required |
| `created_at` | timestamptz | Required |

An index on `account_id` supports per-account token invalidation. Reset tokens are removed atomically when consumed. Profile, problem, contest, submission, and community tables remain planned.

## Implemented Administration Security Tables

`V2__create_administration_security_tables.sql` creates:

### `arena_admin_permission`

| Column | Type | Rules |
|---|---|---|
| `id` | UUID | Primary key |
| `account_id` | UUID | Required FK to `arena_account`, cascade delete |
| `permission` | varchar(32) | Required; check-constrained to `PROBLEM_REVIEW`, `CONTEST_MANAGEMENT`, or `MODERATION` |
| `granted_at` | timestamptz | Required |

The `(account_id, permission)` pair is unique. Authentication loads only the permissions explicitly granted to an account; the account's `ADMIN` marker does not implicitly grant all permissions. Grant/revoke administration is not implemented, so initial grants are provisioned manually.

### `arena_audit_record`

| Column | Type | Rules |
|---|---|---|
| `id` | UUID | Primary key |
| `actor_account_id` | UUID | Required FK to `arena_account`, delete restricted |
| `action` | varchar(100) | Required |
| `target_type` | varchar(100) | Required |
| `target_id` | varchar(128) | Required |
| `reason` | varchar(1000) | Required |
| `occurred_at` | timestamptz | Required |

Indexes support actor/time and target/time history lookups. The audit entity is Hibernate-immutable and its repository exposes insertion only; database-owner privileges can still modify rows, so immutability is enforced at the application persistence boundary, not by a database trigger.

## Implemented User Profile Table

`V3__create_user_profiles.sql` creates `arena_user_profile`:

| Column | Type | Rules |
|---|---|---|
| `account_id` | UUID | Primary key and required FK to `arena_account`, cascade delete |
| `display_name` | varchar(50) | Required |
| `bio` | varchar(500) | Required; defaults to empty text |
| `predefined_image_key` | varchar(24) | Required; defaults to `default`; constrained to the fixed key catalog |

The one-to-one profile/account relationship uses `account_id` as the profile primary key. Profiles are inserted on first read or update, not at registration. Database defaults document the initial values; the application initializes display name from the account username.

## Domain Scaffolding Status

The remaining feature packages contain plain domain records/enums and repository interfaces for planned modules. These records are not JPA entities, and the repository interfaces are persistence ports without Spring Data adapters. No migrations or tables have been added for Problems, Contests, Participation, Submissions, Judging, Leaderboard, Community, moderation/reports, or Notifications. Their data model and persistence ownership must be finalized before schema implementation; see the [domain entity outline](../domain-entity-outline.md).
