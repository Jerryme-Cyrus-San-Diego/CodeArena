package code.arena.judging.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;

@Entity
@Table(name = "arena_test_case_result", uniqueConstraints =
        @UniqueConstraint(name = "uk_arena_test_case_result_attempt_case", columnNames = {"judging_attempt_id", "test_case_id"}))
@Getter
public class TestCaseResult {
    @Id
    private UUID id;
    @Column(name = "judging_attempt_id", nullable = false, updatable = false)
    private UUID judgingAttemptId;
    @Column(name = "test_case_id", nullable = false, updatable = false)
    private UUID testCaseId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TestCaseVerdict verdict;
    @Column(name = "execution_time_millis")
    private Long executionTimeMillis;
    @Column(name = "memory_used_bytes")
    private Long memoryUsedBytes;
    @Column(name = "completed_at", nullable = false, updatable = false)
    private Instant completedAt;

    protected TestCaseResult() {
    }

    public TestCaseResult(
            UUID id,
            UUID judgingAttemptId,
            UUID testCaseId,
            TestCaseVerdict verdict,
            Long executionTimeMillis,
            Long memoryUsedBytes,
            Instant completedAt) {
        this.id = id;
        this.judgingAttemptId = judgingAttemptId;
        this.testCaseId = testCaseId;
        this.verdict = verdict;
        this.executionTimeMillis = executionTimeMillis;
        this.memoryUsedBytes = memoryUsedBytes;
        this.completedAt = completedAt;
    }

}
