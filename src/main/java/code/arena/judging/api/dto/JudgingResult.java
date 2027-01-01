package code.arena.judging.api.dto;

import java.util.UUID;

public record JudgingResult(UUID submissionId, int dispatchVersion, String verdict) {
}
