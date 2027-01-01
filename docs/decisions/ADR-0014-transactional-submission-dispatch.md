# ADR-0014: Transactional Submission Dispatch and Bounded Recovery

## Status
Accepted

## Context
Submission persistence must not lose judging work when the API process or RabbitMQ is unavailable. Broker delivery can be duplicated, and a worker can stop while holding a job. Submissions must retain immutable source and recover from infrastructure failure without presenting it as a participant error.

## Decision
Persist a submission and its outbox row in one PostgreSQL transaction. An API-process scheduler publishes pending outbox rows to a durable RabbitMQ exchange/queue as persistent messages. Publisher confirms and mandatory routing returns are enabled; an outbox row is marked published only after the broker acknowledges and routes its message. Each message includes schema version 1 and the submission dispatch version. Worker claims are serialized against the submission row and accepted only for the current queued dispatch version. A lease is renewed while work proceeds. Infrastructure failure or lease expiry fails the attempt and requeues through a new outbox row/version, up to three attempts by default; exhausted work becomes `FAILED` with `INTERNAL_ERROR`.

## Alternatives Considered
- Publish to RabbitMQ directly inside the submission request: smaller implementation, but a database commit and broker publish cannot be made atomic.
- Synchronous judging in the API process: avoids the broker but blocks requests and couples API availability to compilation/execution.
- Unbounded retries: may cause poison jobs to loop indefinitely and consume worker capacity.

## Rationale
The outbox closes the database-commit/broker-publish gap while preserving asynchronous processing. Versioned idempotent claims tolerate redelivery and delayed stale messages. Leases and bounded retries recover worker crashes while ensuring platform failures are not mislabeled as user-code failures.

## Consequences
The API requires a running RabbitMQ broker for outbox delivery, and deployments must monitor outbox age, queue/dead-letter depth, worker health, and stale leases. Publish may occur before the database transaction commits or be repeated after uncertain delivery, so consumers must remain idempotent. Retry count and lease duration are configurable; broker publisher behavior still needs integration coverage.

## References
- [Submissions module](../architecture/modules/submissions.md)
- [Judging module](../architecture/modules/judging.md)
- [Database schema](../database/schema.md)
- [API contracts](../api/api-contracts.md)
