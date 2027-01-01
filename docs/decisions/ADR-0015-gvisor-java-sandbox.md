# ADR-0015: gVisor-Isolated Java Judging and Output Comparison

## Status
Accepted

## Context
Participant source is untrusted and must not execute in the API process or access platform data, the network, or the worker host. The first judging vertical slice needs a bounded execution model and a deterministic comparison rule.

## Decision
Run complete Java 21 programs in Linux Docker containers configured with the `runsc` gVisor runtime. Compile `Main.java` in a bounded container, then execute the compiled program once per test case. Disable network access; use a read-only container root, read-only source/input mounts, a dedicated compile-output mount, non-root UID, dropped capabilities, no-new-privileges, PID/CPU/memory limits, execution timeout, bounded output capture, and temporary workspace cleanup. Compare whitespace-separated output tokens exactly and in order. Accept Java source up to 131,072 UTF-8 bytes by default.

## Alternatives Considered
- Execute source directly in the Spring Boot JVM: rejected because participant code would share the API process and its privileges.
- Use ordinary Docker isolation without a sandbox runtime: offers process and namespace isolation but weaker defense against container-kernel escape.
- Compare output byte-for-byte: rejected because formatting whitespace should not change answer correctness.
- Normalize all token content or token order: rejected because it would accept semantically different outputs.

## Rationale
The gVisor runtime adds a userspace kernel boundary to container controls. Token comparison matches the agreed initial platform behavior: arbitrary whitespace is ignored, but token value and order remain significant. Limits are bounded both by problem configuration and worker-level ceilings.

## Consequences
The worker requires Linux, Docker with `runsc` installed and configured, and access to the selected Java 21 JDK image. The development host is Windows and cannot verify real gVisor execution; a Linux gVisor smoke test is a release prerequisite. A fixed `Main` class contract excludes package declarations and differently named entry points. gVisor is defense in depth, not a guarantee against host compromise; the worker host and Docker daemon remain trusted infrastructure. Runtime and memory measurements are currently best-effort/null where Docker does not provide portable values.

## References
- [Judging module](../architecture/modules/judging.md)
- [Submissions module](../architecture/modules/submissions.md)
- [Development setup](../development/setup.md)
