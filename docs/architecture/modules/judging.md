# Judging Module

## Purpose

Coordinate asynchronous evaluation of untrusted Java submissions in an independent worker process and persist authoritative attempt results.

## Scope

The initial implementation evaluates complete Java programs using standard input/output and whitespace-token output comparison. Function-based judging, other languages, contest policy, and participant-facing judging endpoints are not included.

## Responsibilities

- Validate versioned RabbitMQ job metadata and idempotently claim work.
- Load problem limits and test cases, including hidden cases, for worker-only use.
- Compile and execute submitted source in the gVisor-configured container runtime.
- Persist per-test results, total execution time, final verdict, and attempt state.
- Retry infrastructure failures, renew active leases, and recover expired work.

## Domain Model

- `JudgingJob`: schema version, submission UUID, and dispatch version.
- `JudgingAttempt`: attempt number, submission, status (`RUNNING`, `COMPLETED`, `FAILED`), and timestamps.
- `TestCaseResult`: attempt, test-case ID, participant verdict, resource measurements, and completion time.
- `JudgingWorkItem`: claimed source, attempt, problem limits, and ordered test cases.
- `TestCaseVerdict`: `ACCEPTED`, `WRONG_ANSWER`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, or `RUNTIME_ERROR`.
- `JavaSandbox` is the execution port; `GVisorJavaSandbox` is the Linux/Docker adapter.

## Business Rules

- A worker claims only a queued submission with the matching dispatch version. Unsupported job schema versions are rejected; duplicate/stale messages do not start another attempt.
- Attempts are bounded (default 3); active work uses a renewable lease (default 120 seconds). Expired leases are retried or completed as internal failure when the attempt budget is exhausted.
- Test cases run in their configured order and stop on the first non-accepted verdict.
- Output comparison splits on whitespace and compares tokens exactly in order; whitespace-only output is equivalent to empty output.
- Compilation errors are participant verdicts. Docker/gVisor/runtime infrastructure failures are retried and are not reported as compilation/runtime errors for the participant.
- Hidden test data is supplied to worker internals only and is never included in submission API responses.

## Dependencies

- Submissions owns lifecycle, source, dispatch, and final verdict.
- Problems owns time/memory limits and ordered sample/hidden test-case data.
- PostgreSQL stores attempts/results; RabbitMQ carries jobs.
- A Linux Docker host with `runsc` (gVisor) and the configured Java 21 JDK image is required to execute real submissions.

## Public Interfaces

There is no participant-facing Judging API. `JudgingService` handles internal `JudgingJob` messages, and `JavaSandbox` defines compile/execute/cleanup behavior. The listener is active only with the `judging-worker` profile; the outbox publisher runs in the API process. RabbitMQ exchange, durable queue, routing key, dead-letter topology, message schema, and dispatch-version header are defined in `JudgingMessagingConfiguration`.

## Database Design

Flyway V5 creates `arena_judging_attempt` and `arena_test_case_result`. Attempt number is unique within a submission. A test-case result is unique for each attempt/test-case pair and references the source Problem test case with delete restriction. Test details remain absent from result/API DTOs. See [database schema](../../database/schema.md).

## Security

The application server never invokes participant code. Worker execution requires Linux and Docker `--runtime=runsc`; containers have no network, a read-only root, read-only source/input mounts, a dedicated writable compile output, dropped capabilities, no-new-privileges, non-root UID, PID/CPU/memory limits, execution timeout, and bounded output capture. Workspaces are temporary and removed after use. Worker deployment must not expose application secrets or Docker socket access to participant code.

The worker Docker daemon/socket remains a trusted privileged infrastructure boundary; gVisor reduces container-kernel exposure but does not eliminate host risk. A Linux `runsc` smoke test has been exercised in the development WSL environment; production deployment still requires environment-specific security and operational validation.

## Failure Handling

Malformed messages are rejected without requeue. Missing submissions and stale dispatches are acknowledged as no-ops. Compilation failures complete with `COMPILATION_ERROR`; output mismatch and execution resource violations produce participant verdicts. Infrastructure errors requeue through a new transactional outbox version, bounded by the attempt count. Expired leases cover worker crashes. Sandbox workspace preparation, Docker startup, stream capture, timeout, and cleanup failures surface as infrastructure errors.

## Testing

`OutputComparatorTests` covers whitespace equivalence, token order/content, and empty output. `JudgingStateServiceTests` covers unsupported schemas, stale dispatch idempotency, retry dispatch-version changes, expired-lease recovery, and attempt exhaustion. PostgreSQL/Testcontainers verifies persistence and API behavior. `JudgingRabbitMqIntegrationTests` exercises broker-confirmed outbox publishing, listener decoding, and the unroutable-message pending behavior against a real RabbitMQ container. `GVisorJavaSandboxIntegrationTests` is opt-in with `-Dcodearena.judging.gvisor.integration=true` and checks Linux `runsc` compilation/execution, verdict classification, and workspace cleanup. The RabbitMQ and state-service tests run in the normal test suite; gVisor execution requires a Linux Docker host configured with `runsc`.

## Implementation Status

**Implemented; local infrastructure verification completed.** RabbitMQ container integration tests cover confirmed publication, listener decoding, and unroutable delivery. The opt-in Linux gVisor tests cover compilation, verdict classification, and workspace cleanup, and an API-to-broker-to-worker submission completed as `ACCEPTED` in the development environment. Deployment-specific operational validation and explicit adversarial-isolation/resource-limit tests remain outstanding.
