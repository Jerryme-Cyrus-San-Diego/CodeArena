package code.arena.judging.domain;

import java.time.Instant;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getJudgingAttemptId() {
        return judgingAttemptId;
    }

    public void setJudgingAttemptId(UUID judgingAttemptId) {
        this.judgingAttemptId = judgingAttemptId;
    }

    public UUID getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(UUID testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public Long getExecutionTimeMillis() {
        return executionTimeMillis;
    }

    public void setExecutionTimeMillis(Long executionTimeMillis) {
        this.executionTimeMillis = executionTimeMillis;
    }

    public Long getMemoryUsedBytes() {
        return memoryUsedBytes;
    }

    public void setMemoryUsedBytes(Long memoryUsedBytes) {
        this.memoryUsedBytes = memoryUsedBytes;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
