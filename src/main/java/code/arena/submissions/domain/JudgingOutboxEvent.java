package code.arena.submissions.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "arena_judging_outbox", uniqueConstraints =
        @UniqueConstraint(name = "uk_arena_judging_outbox_dispatch", columnNames = {"submission_id", "dispatch_version"}))
public class JudgingOutboxEvent {
    @Id
    private UUID id;

    @Column(name = "submission_id", nullable = false, updatable = false)
    private UUID submissionId;

    @Column(name = "dispatch_version", nullable = false, updatable = false)
    private int dispatchVersion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected JudgingOutboxEvent() {
    }

    public JudgingOutboxEvent(UUID submissionId, int dispatchVersion, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.submissionId = submissionId;
        this.dispatchVersion = dispatchVersion;
        this.createdAt = createdAt;
    }

    public UUID getSubmissionId() {
        return submissionId;
    }

    public int getDispatchVersion() {
        return dispatchVersion;
    }

    public boolean isPublished() {
        return publishedAt != null;
    }

    public void markPublished(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }
}
