# ADR-0004: RabbitMQ for Judging Jobs

## Status
Accepted

## Context
Judging jobs require durable asynchronous delivery, acknowledgements, retries, and independent worker consumption.

## Decision
Use RabbitMQ for judging and other asynchronous infrastructure events.

## Alternatives Considered
- Database polling: simpler initially but less efficient and harder to scale.
- Kafka: more durable event-platform capabilities but unnecessary initial complexity.

## Rationale
RabbitMQ matches task-queue semantics and has Spring AMQP support.

## Consequences
The system must define acknowledgement, retry, dead-letter, duplicate, and requeue behavior. RabbitMQ availability must not corrupt persisted submissions.

## References
- `docs/specs.md`, section 5.4

