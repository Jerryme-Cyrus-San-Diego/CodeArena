package code.arena.problems.domain;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProblemReview {
    private UUID id;
    private UUID problemId;
    private UUID reviewerAccountId;
    private ProblemReviewDecision decision;
    private String feedback;

    public ProblemReview() {
    }

    public ProblemReview(UUID id, UUID problemId, UUID reviewerAccountId, ProblemReviewDecision decision, String feedback) {
        this.id = id;
        this.problemId = problemId;
        this.reviewerAccountId = reviewerAccountId;
        this.decision = decision;
        this.feedback = feedback;
    }

}
