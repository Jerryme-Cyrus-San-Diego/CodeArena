package code.arena.problems.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ProblemProposalRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String inputFormat,
        @NotBlank String outputFormat,
        @NotBlank String constraints,
        String difficultySuggestion) {
}
