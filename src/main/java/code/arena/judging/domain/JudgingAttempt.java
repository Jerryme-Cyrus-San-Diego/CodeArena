package code.arena.judging.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JudgingAttempt {
    private UUID id;
    private UUID submissionId;
    private int attemptNumber;
    private String outcome;
    private Instant startedAt;
    private Instant completedAt;

    public JudgingAttempt() {
    }

    public JudgingAttempt(UUID id, UUID submissionId, int attemptNumber, String outcome, Instant startedAt, Instant completedAt) {
        this.id = id;
        this.submissionId = submissionId;
        this.attemptNumber = attemptNumber;
        this.outcome = outcome;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

}
