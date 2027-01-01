package code.arena.problems.api.dto;

import code.arena.problems.domain.ProblemReviewDecision;

import java.time.Instant;
import java.util.UUID;

public record ProblemReviewResponse(
        UUID reviewerAccountId,
        ProblemReviewDecision decision,
        String feedback,
        Instant createdAt) {
}
