package code.arena.community.domain;

import java.time.Instant;
import java.util.UUID;

public class Comment {
    private UUID id;
    private UUID authorAccountId;
    private UUID problemId;
    private String content;
    private Instant createdAt;

    public Comment() {
    }

    public Comment(UUID id, UUID authorAccountId, UUID problemId, String content, Instant createdAt) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.problemId = problemId;
        this.content = content;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
