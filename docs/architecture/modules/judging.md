# Judging Module

## Purpose

Orchestrate independent and isolated evaluation of submitted Java programs.

## Scope

The planned module dispatches judging jobs and coordinates worker results, retries, execution constraints, test-case outcomes, and final verdicts. Arbitrary participant code must execute outside the Spring Boot process.

## Responsibilities

- Define and validate a versioned judging-job/result contract.
- Dispatch work to independent workers and reconcile outcomes.
- Manage retries and duplicate delivery idempotently.
- Retrieve test cases through a controlled Problems interface.
- Persist or coordinate judging attempts, verdicts, and execution metrics through Submissions.

## Domain Model

Planned concepts include judging job, judging attempt, test-case result, execution metrics, worker outcome, and verdict. The initial model is standard input/output for complete Java programs; function-based judging is future scope.

## Business Rules

- Evaluate multiple test cases and compare actual and expected output by a documented comparison rule.
- Enforce configured time and memory limits.
- A completed submission receives a verdict; worker or infrastructure failure is `INTERNAL_ERROR` only after retries are exhausted.
- Duplicate delivery must not produce conflicting final results.
- Hidden test-case contents remain unavailable to participants.

## Dependencies

- Submissions for source, lifecycle, and persisted result updates.
- Problems for execution limits and controlled hidden-test access.
- RabbitMQ for asynchronous job delivery.
- Independent judging workers for compilation and execution.

## Public Interfaces

No judging API, queue contract, or worker implementation is present. Planned interfaces are broker job/result messages and internal orchestration services; schemas and retry semantics must be defined before implementation.

## Database Design

No judging-attempt or test-case-result tables exist. Persistence ownership and relations to submissions and test cases remain to be designed.

## Security

Submitted programs are untrusted. Workers must use isolated, network-disabled execution environments with restricted filesystem access and CPU, memory, and timeout limits. Workers must not access application secrets or shared infrastructure credentials. The application server must never execute participant code.

## Failure Handling

Account for worker crashes, interrupted execution, broker outages, duplicate messages, and stuck jobs. Retry only according to a bounded policy; reconcile interrupted work and distinguish infrastructure failure from participant verdicts.

## Testing

Future tests must cover job contract validation, retries, duplicate delivery, worker failures, verdict calculation, resource-limit enforcement, isolation, and hidden-test non-disclosure.

## Implementation Status

**Planned.** Judging orchestration, queue contracts, isolated workers, and execution are not implemented.
