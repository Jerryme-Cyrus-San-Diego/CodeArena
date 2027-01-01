package code.arena.users.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @NotBlank @Size(max = 50) String displayName,
        @NotNull @Size(max = 500) String bio,
        @NotBlank @Pattern(regexp = "default|algorithm|brackets|binary|terminal") String predefinedImageKey) {
}
