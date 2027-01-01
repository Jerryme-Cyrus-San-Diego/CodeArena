# Database Schema

The primary database is PostgreSQL. Schema migrations are managed with Flyway.

## Implemented Identity Tables

Account persistence is owned by the Account module (`code.arena.account.domain` and `code.arena.account.persistence`); password-reset persistence is owned by Identity/Auth (`code.arena.auth`). User profile persistence is owned by Users.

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

An index on `account_id` supports per-account token invalidation. Reset tokens are removed atomically when consumed.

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

## Implemented Problem Tables

`V4__create_problem_management_tables.sql` creates:

### `arena_problem`

| Column | Type | Rules |
|---|---|---|
| `id` | UUID | Primary key |
| `author_account_id` | UUID | Required FK to `arena_account`, delete restricted |
| `title` | varchar(120) | Required |
| `description` | text | Required |
| `input_format` | text | Required |
| `output_format` | text | Required |
| `problem_constraints` | text | Required |
| `difficulty` | varchar(16) | `EASY`, `MEDIUM`, or `HARD` |
| `supported_language` | varchar(24) | Required; currently `JAVA` only |
| `time_limit_millis` | bigint | Required and positive |
| `memory_limit_bytes` | bigint | Required and positive |
| `publication_status` | varchar(24) | `DRAFT`, `PENDING_REVIEW`, `PUBLISHED`, `REJECTED`, or `ARCHIVED` |

An index on `(publication_status, difficulty, title, id)` supports public browse
and filtering.

### `arena_problem_test_case`

Stores `id` (UUID), `problem_id`, `sort_order`, `visibility` (`SAMPLE` or
`HIDDEN`), `input`, and `expected_output`. `problem_id` cascades on problem
deletion; visibility and nonnegative ordering are check-constrained; each
`(problem_id, visibility, sort_order)` is unique.

### `arena_problem_hint`

Stores `id`, `problem_id`, `sort_order`, and `content` (up to 2000 characters).
Problem deletion cascades; ordering is nonnegative and unique per problem.

### `arena_problem_review`

Stores `id`, `problem_id`, `reviewer_account_id`, `decision` (`APPROVE` or
`REJECT`), `feedback`, and `created_at`. Problem deletion cascades; reviewer
Account deletion is restricted. An index on `(problem_id, created_at)` supports
review history. Each review round is a separate retained row.

Review/archive operations insert into the Administration-owned
`arena_audit_record` within the same transaction. The schema contains no
hidden-case encryption or separate database identity for the judging worker.
Hidden cases are available to trusted worker application code; deployment must
isolate worker credentials and network access.


## Implemented User Profile Table

`V3__create_user_profiles.sql` creates `arena_user_profile`:

| Column | Type | Rules |
|---|---|---|
| `account_id` | UUID | Primary key and required FK to `arena_account`, cascade delete |
| `display_name` | varchar(50) | Required |
| `bio` | varchar(500) | Required; defaults to empty text |
| `predefined_image_key` | varchar(24) | Required; defaults to `default`; constrained to the fixed key catalog |

The one-to-one profile/account relationship uses `account_id` as the profile primary key. Profiles are inserted on first read or update, not at registration. Database defaults document the initial values; the application initializes display name from the account username.

## Implemented Submission and Judging Tables

`V5__create_submission_judging_tables.sql` creates:

### `arena_submission`

Stores immutable source and author/problem/language/time fields, plus lifecycle
state, final verdict, optional execution metrics, dispatch version, lease
expiry, and an optimistic-lock version. Language is constrained to `JAVA`;
status and verdict values are check-constrained. Account and Problem deletion
are restricted while submissions exist. An `(author_account_id, submitted_at
DESC, id)` index supports owner history; `(status, lease_expires_at)` supports
stale-lease recovery.

### `arena_judging_outbox`

Stores an event ID, submission ID, dispatch version, creation time, and
optional publish time. The `(submission_id, dispatch_version)` pair is
unique; deleting a submission cascades to outbox rows. An index on
`(published_at, created_at)` supports pending-event polling.

### `arena_judging_attempt`

Stores an attempt ID, submission ID, positive attempt number, state, and start
and completion timestamps. The attempt number is unique per submission;
deleting a submission cascades to its attempts.

### `arena_test_case_result`

Stores a result ID, attempt ID, test-case ID, verdict, optional execution and
memory metrics, and completion time. Each attempt/test-case pair is unique.
Deleting an attempt cascades to results; deleting a Problem test case is
restricted while results refer to it.

Submissions and their initial outbox events are inserted in one transaction.
Dispatch versions and worker leases provide idempotent claims and bounded
recovery. Result rows contain test-case identifiers and verdict/metrics, not
test inputs or expected outputs.

## Remaining Domain Scaffolding

Contests, Participation, Leaderboard, Community, moderation/reports, and
Notifications remain planned and have no corresponding tables. Their data
model and persistence ownership must be finalized before schema
implementation; see the [domain entity outline](../domain-entity-outline.md).
