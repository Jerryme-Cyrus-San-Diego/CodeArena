package code.arena.contests.domain;

import java.util.UUID;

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

    public UUID getContestId() {
        return contestId;
    }

    public void setContestId(UUID contestId) {
        this.contestId = contestId;
    }

    public UUID getProblemId() {
        return problemId;
    }

    public void setProblemId(UUID problemId) {
        this.problemId = problemId;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
