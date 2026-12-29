package code.arena.problems.domain;

import java.util.UUID;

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

    public UUID getReviewerAccountId() {
        return reviewerAccountId;
    }

    public void setReviewerAccountId(UUID reviewerAccountId) {
        this.reviewerAccountId = reviewerAccountId;
    }

    public ProblemReviewDecision getDecision() {
        return decision;
    }

    public void setDecision(ProblemReviewDecision decision) {
        this.decision = decision;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
