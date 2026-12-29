package code.arena.auth.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmationRequest(
        @NotBlank
        @Size(min = 43, max = 43)
        String token,
        @NotBlank
        @Size(min = 12, max = 72)
        String newPassword) {
}
