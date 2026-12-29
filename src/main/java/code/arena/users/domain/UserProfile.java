package code.arena.users.domain;

import java.util.UUID;

public record UserProfile(UUID accountId, String predefinedImageKey) {
}
