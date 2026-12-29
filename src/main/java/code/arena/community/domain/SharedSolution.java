package code.arena.community.domain;

import java.time.Instant;
import java.util.UUID;

public class SharedSolution {
    private UUID id;
    private UUID authorAccountId;
    private UUID problemId;
    private String explanation;
    private Instant createdAt;

    public SharedSolution() {
    }

    public SharedSolution(UUID id, UUID authorAccountId, UUID problemId, String explanation, Instant createdAt) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.problemId = problemId;
        this.explanation = explanation;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAuthorAccountId() {
        return authorAccountId;
    }

    public void setAuthorAccountId(UUID authorAccountId) {
        this.authorAccountId = authorAccountId;
    }

    public UUID getProblemId() {
        return problemId;
    }

    public void setProblemId(UUID problemId) {
        this.problemId = problemId;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
