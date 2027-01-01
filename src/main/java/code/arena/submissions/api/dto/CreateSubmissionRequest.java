package code.arena.submissions.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSubmissionRequest(
        @NotNull UUID problemId,
        @NotBlank @Size(max = 131_072) String sourceCode,
        @NotBlank @Pattern(regexp = "JAVA") String language) {
}
