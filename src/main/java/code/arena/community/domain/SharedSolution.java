package code.arena.community.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

}
