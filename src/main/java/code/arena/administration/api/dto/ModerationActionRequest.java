package code.arena.administration.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ModerationActionRequest(
        @NotNull UUID targetAccountId,
        @NotBlank String actionType,
        @NotBlank String reason) {
}
