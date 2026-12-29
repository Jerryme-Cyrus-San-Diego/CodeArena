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

## Domain Scaffolding Status

The other feature packages now contain plain domain records/enums and repository interfaces for planned modules. These records are not JPA entities, and the repository interfaces are persistence ports without Spring Data adapters. No migrations, database tables, constraints, or indexes have been added for Users, Problems, Contests, Participation, Submissions, Judging, Leaderboard, Community, Administration, or Notifications. Their data model and persistence ownership must be finalized before schema implementation; see the [domain entity outline](../domain-entity-outline.md).
