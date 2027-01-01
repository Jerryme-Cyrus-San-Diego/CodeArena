package code.arena.judging.api.dto;

import java.util.UUID;

public record JudgingJob(int schemaVersion, UUID submissionId, int dispatchVersion) {
}
