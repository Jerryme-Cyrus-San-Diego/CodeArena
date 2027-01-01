package code.arena.submissions.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateSubmissionRequest(
        @NotNull UUID problemId,
        UUID contestId,
        @NotBlank String sourceCode,
        @NotBlank String language) {
}
