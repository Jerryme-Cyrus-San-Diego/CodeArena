package code.arena.judging.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TestCaseResult {
    private UUID id;
    private UUID judgingAttemptId;
    private UUID testCaseId;
    private String verdict;
    private Long executionTimeMillis;
    private Long memoryUsedBytes;
    private Instant completedAt;

    public TestCaseResult() {
    }

    public TestCaseResult(UUID id, UUID judgingAttemptId, UUID testCaseId, String verdict,
                        Long executionTimeMillis, Long memoryUsedBytes, Instant completedAt) {
        this.id = id;
        this.judgingAttemptId = judgingAttemptId;
        this.testCaseId = testCaseId;
        this.verdict = verdict;
        this.executionTimeMillis = executionTimeMillis;
        this.memoryUsedBytes = memoryUsedBytes;
        this.completedAt = completedAt;
    }

}
