package code.arena.problems.domain;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

}
