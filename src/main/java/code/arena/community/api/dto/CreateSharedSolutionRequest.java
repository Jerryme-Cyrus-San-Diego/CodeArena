package code.arena.community.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSharedSolutionRequest(@NotBlank String explanation) {
}
