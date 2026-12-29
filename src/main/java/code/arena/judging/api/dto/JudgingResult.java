package code.arena.judging.api.dto;

import java.util.UUID;

public record JudgingResult(UUID submissionId, String verdict) {
}
