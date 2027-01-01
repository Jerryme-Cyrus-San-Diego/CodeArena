package code.arena.users.api.dto;

import java.util.UUID;

public record UserProfileResponse(UUID accountId, String username, String predefinedImageKey) {
}
