package code.arena.notifications.api.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String type,
        String message,
        Instant createdAt,
        Instant readAt) {
}
