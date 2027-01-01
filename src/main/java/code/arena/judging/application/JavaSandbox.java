package code.arena.judging.application;

import java.util.UUID;

public interface JavaSandbox {
    CompiledJavaProgram compile(
            UUID submissionId, UUID attemptId, String sourceCode, long memoryLimitBytes);

    SandboxExecutionResult execute(
            CompiledJavaProgram program,
            UUID testCaseId,
            String input,
            String expectedOutput,
            long timeLimitMillis,
            long memoryLimitBytes);

    void cleanup(CompiledJavaProgram program);
}
