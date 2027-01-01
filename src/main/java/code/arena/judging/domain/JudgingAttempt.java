package code.arena.judging.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "arena_judging_attempt", uniqueConstraints =
        @UniqueConstraint(name = "uk_arena_judging_attempt_number", columnNames = {"submission_id", "attempt_number"}))
@Getter
public class JudgingAttempt {
    @Id
    private UUID id;
    @Column(name = "submission_id", nullable = false, updatable = false)
    private UUID submissionId;
    @Column(name = "attempt_number", nullable = false, updatable = false)
    private int attemptNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private JudgingAttemptStatus status;
    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;

    protected JudgingAttempt() {
    }

    public JudgingAttempt(UUID id, UUID submissionId, int attemptNumber, Instant startedAt) {
        this.id = id;
        this.submissionId = submissionId;
        this.attemptNumber = attemptNumber;
        this.status = JudgingAttemptStatus.RUNNING;
        this.startedAt = startedAt;
    }

    public void complete(Instant completedAt) {
        if (status != JudgingAttemptStatus.RUNNING) {
            throw new IllegalStateException("Only a running attempt can complete");
        }
        status = JudgingAttemptStatus.COMPLETED;
        this.completedAt = completedAt;
    }

    public void fail(Instant completedAt) {
        if (status != JudgingAttemptStatus.RUNNING) {
            throw new IllegalStateException("Only a running attempt can fail");
        }
        status = JudgingAttemptStatus.FAILED;
        this.completedAt = completedAt;
    }

    public boolean isRunning() {
        return status == JudgingAttemptStatus.RUNNING;
    }
}
