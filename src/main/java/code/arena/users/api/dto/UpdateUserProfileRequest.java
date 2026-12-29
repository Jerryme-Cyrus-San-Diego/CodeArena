package code.arena.users.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserProfileRequest(@NotBlank String predefinedImageKey) {
}
