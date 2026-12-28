# Submissions Module

**Purpose:** Preserve submitted source code and submission outcomes.

**Scope:** Submission creation, immutable source records, timestamps, lifecycle states, verdicts, and execution metrics.

**Status:** Planned.

**Domain model:** Submission, language, status, verdict, judging attempt, test-case result, and execution metrics.

**Dependencies:** Identity, Users, Problems, Judging, PostgreSQL, RabbitMQ.

**Business rules:** A submission belongs to an existing user and problem. Previous submissions are never overwritten. Infrastructure failures are not participant errors.

