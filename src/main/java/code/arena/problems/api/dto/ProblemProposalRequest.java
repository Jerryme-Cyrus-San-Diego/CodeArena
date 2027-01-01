package code.arena.problems.api.dto;

import code.arena.problems.domain.ProblemDifficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProblemProposalRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 20_000) String description,
        @NotBlank @Size(max = 5_000) String inputFormat,
        @NotBlank @Size(max = 5_000) String outputFormat,
        @NotBlank @Size(max = 5_000) String constraints,
        @NotNull ProblemDifficulty difficulty,
        @Positive long timeLimitMillis,
        @Positive long memoryLimitBytes,
        @NotEmpty List<@Valid ProblemTestCaseRequest> samples,
        @NotEmpty List<@Valid ProblemTestCaseRequest> hiddenTestCases,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 2_000) String> hints) {
}
