package code.arena.judging.domain;

import java.time.Instant;
import java.util.UUID;

public class JudgingAttempt {
    private UUID id;
    private UUID submissionId;
    private int attemptNumber;
    private String outcome;
    private Instant startedAt;
    private Instant completedAt;

    public JudgingAttempt() {
    }

    public JudgingAttempt(UUID id, UUID submissionId, int attemptNumber, String outcome, Instant startedAt, Instant completedAt) {
        this.id = id;
        this.submissionId = submissionId;
        this.attemptNumber = attemptNumber;
        this.outcome = outcome;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(UUID submissionId) {
        this.submissionId = submissionId;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
