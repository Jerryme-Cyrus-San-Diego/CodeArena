# Judging Module

**Purpose:** Orchestrate isolated evaluation of submitted Java programs.

**Scope:** Judging jobs, worker results, retries, duplicate delivery, execution limits, and verdict calculation.

**Status:** Planned.

**Dependencies:** Submissions, Problems, RabbitMQ, independent judging workers.

**Security:** Participant code executes outside the application process in a network-disabled, filesystem-restricted environment with CPU, memory, and timeout limits.

**Failure handling:** Duplicate delivery must be idempotent; infrastructure failures must produce INTERNAL_ERROR only after retries are exhausted.

