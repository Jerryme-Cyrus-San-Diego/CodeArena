package code.arena.community.api.dto;

import java.util.UUID;

public record SharedSolutionResponse(UUID id, UUID authorAccountId, String explanation) {
}
