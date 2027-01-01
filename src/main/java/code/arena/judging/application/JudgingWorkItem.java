package code.arena.judging.application;

import java.util.List;
import java.util.UUID;

public record JudgingWorkItem(
        UUID submissionId,
        int dispatchVersion,
        UUID attemptId,
        int attemptNumber,
        String sourceCode,
        long timeLimitMillis,
        long memoryLimitBytes,
        List<JudgingTestCase> testCases) {
}
