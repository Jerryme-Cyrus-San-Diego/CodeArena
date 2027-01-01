package code.arena.problems.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProblemTestCaseRequest(
        @NotNull @Size(max = 100_000) String input,
        @NotNull @Size(max = 100_000) String expectedOutput) {
}
