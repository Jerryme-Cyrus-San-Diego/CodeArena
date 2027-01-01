package code.arena.community.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

}
