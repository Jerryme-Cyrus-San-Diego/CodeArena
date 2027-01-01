package code.arena.administration.api.dto;

import java.time.Instant;
import java.util.UUID;

public record ModerationActionResponse(
        UUID id,
        UUID administratorAccountId,
        UUID targetAccountId,
        String actionType,
        Instant createdAt) {
}
