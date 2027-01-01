package code.arena.problems.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "arena_problem_review")
@Getter
public class ProblemReview {

    @Id
    private UUID id;

    @Column(name = "problem_id", nullable = false)
    private UUID problemId;

    @Column(name = "reviewer_account_id", nullable = false)
    private UUID reviewerAccountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ProblemReviewDecision decision;

    @Column(nullable = false, length = 2000)
    private String feedback;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ProblemReview() {
    }

    public ProblemReview(
            UUID id,
            UUID problemId,
            UUID reviewerAccountId,
            ProblemReviewDecision decision,
            String feedback,
            Instant createdAt) {
        this.id = id;
        this.problemId = problemId;
        this.reviewerAccountId = reviewerAccountId;
        this.decision = decision;
        this.feedback = feedback;
        this.createdAt = createdAt;
    }
}
