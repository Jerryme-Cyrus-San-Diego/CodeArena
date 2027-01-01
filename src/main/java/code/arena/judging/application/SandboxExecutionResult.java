package code.arena.judging.application;

import code.arena.judging.domain.TestCaseVerdict;

public record SandboxExecutionResult(
        TestCaseVerdict verdict,
        long executionTimeMillis,
        Long memoryUsedBytes) {
}
