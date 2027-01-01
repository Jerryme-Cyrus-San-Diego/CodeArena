package code.arena.submissions.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;

@Entity
@Table(name = "arena_submission")
@Getter
public class Submission {
    @Id
    private UUID id;
    @Column(name = "author_account_id", nullable = false, updatable = false)
    private UUID authorAccountId;
    @Column(name = "problem_id", nullable = false, updatable = false)
    private UUID problemId;
    @Column(name = "source_code", nullable = false, updatable = false, columnDefinition = "TEXT")
    private String sourceCode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16, updatable = false)
    private SubmissionLanguage language;
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SubmissionStatus status;
    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private SubmissionVerdict verdict;
    @Column(name = "execution_time_millis")
    private Long executionTimeMillis;
    @Column(name = "memory_used_bytes")
    private Long memoryUsedBytes;
    @Column(name = "dispatch_version", nullable = false)
    private int dispatchVersion;
    @Column(name = "lease_expires_at")
    private Instant leaseExpiresAt;
    @Version
    private long entityVersion;

    protected Submission() {
    }

    public Submission(
            UUID id,
            UUID authorAccountId,
            UUID problemId,
            String sourceCode,
            SubmissionLanguage language,
            Instant submittedAt) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.problemId = problemId;
        this.sourceCode = sourceCode;
        this.language = language;
        this.submittedAt = submittedAt;
        this.status = SubmissionStatus.QUEUED;
        this.dispatchVersion = 1;
    }

    public void beginAttempt(int version, Instant leaseExpiry) {
        if (version != dispatchVersion || status != SubmissionStatus.QUEUED) {
            throw new IllegalStateException("Submission is not available for this judging job");
        }
        status = SubmissionStatus.COMPILING;
        leaseExpiresAt = leaseExpiry;
    }

    public void beginJudging() {
        if (status != SubmissionStatus.COMPILING) {
            throw new IllegalStateException("Submission is not compiling");
        }
        status = SubmissionStatus.JUDGING;
    }

    public void renewLease(Instant leaseExpiry) {
        if (status != SubmissionStatus.COMPILING && status != SubmissionStatus.JUDGING) {
            throw new IllegalStateException("Only an active submission can renew its lease");
        }
        leaseExpiresAt = leaseExpiry;
    }

    public void requeue() {
        if (status != SubmissionStatus.COMPILING && status != SubmissionStatus.JUDGING) {
            throw new IllegalStateException("Only an active submission can be retried");
        }
        status = SubmissionStatus.QUEUED;
        verdict = null;
        leaseExpiresAt = null;
        dispatchVersion++;
    }

    public void complete(SubmissionVerdict finalVerdict, Long executionTimeMillis, Long memoryUsedBytes) {
        if (status != SubmissionStatus.COMPILING && status != SubmissionStatus.JUDGING) {
            throw new IllegalStateException("Only an active submission can be completed");
        }
        if (finalVerdict == null || finalVerdict == SubmissionVerdict.INTERNAL_ERROR) {
            throw new IllegalArgumentException("A completed submission requires a participant verdict");
        }
        status = SubmissionStatus.COMPLETED;
        verdict = finalVerdict;
        this.executionTimeMillis = executionTimeMillis;
        this.memoryUsedBytes = memoryUsedBytes;
        leaseExpiresAt = null;
    }

    public void failInternally() {
        if (status != SubmissionStatus.QUEUED
                && status != SubmissionStatus.COMPILING
                && status != SubmissionStatus.JUDGING) {
            throw new IllegalStateException("Only an unfinished submission can fail");
        }
        status = SubmissionStatus.FAILED;
        verdict = SubmissionVerdict.INTERNAL_ERROR;
        leaseExpiresAt = null;
    }
}
