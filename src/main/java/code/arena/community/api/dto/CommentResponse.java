package code.arena.community.api.dto;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(UUID id, UUID authorAccountId, String content, Instant createdAt) {
}
