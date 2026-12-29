package code.arena.submissions.api.dto;

import code.arena.submissions.domain.SubmissionStatus;
import code.arena.submissions.domain.SubmissionVerdict;

import java.time.Instant;
import java.util.UUID;

public record SubmissionResponse(
        UUID id,
        UUID problemId,
        Instant submittedAt,
        SubmissionStatus status,
        SubmissionVerdict verdict) {
}
