package code.arena.contests.domain;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContestProblem {
    private UUID contestId;
    private UUID problemId;
    private int displayOrder;

    public ContestProblem() {
    }

    public ContestProblem(UUID contestId, UUID problemId, int displayOrder) {
        this.contestId = contestId;
        this.problemId = problemId;
        this.displayOrder = displayOrder;
    }

}
