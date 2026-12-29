package code.arena.problems.domain;

import java.util.UUID;

public class Hint {
    private UUID id;
    private UUID problemId;
    private UUID authorAccountId;
    private String content;

    public Hint() {
    }

    public Hint(UUID id, UUID problemId, UUID authorAccountId, String content) {
        this.id = id;
        this.problemId = problemId;
        this.authorAccountId = authorAccountId;
        this.content = content;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProblemId() {
        return problemId;
    }

    public void setProblemId(UUID problemId) {
        this.problemId = problemId;
    }

    public UUID getAuthorAccountId() {
        return authorAccountId;
    }

    public void setAuthorAccountId(UUID authorAccountId) {
        this.authorAccountId = authorAccountId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
