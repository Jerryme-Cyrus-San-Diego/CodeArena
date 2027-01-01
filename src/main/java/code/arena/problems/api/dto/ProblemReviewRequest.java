package code.arena.problems.api.dto;

import code.arena.problems.domain.ProblemReviewDecision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProblemReviewRequest(
        @NotNull ProblemReviewDecision decision,
        @NotNull @Size(max = 2_000) String feedback) {
}
