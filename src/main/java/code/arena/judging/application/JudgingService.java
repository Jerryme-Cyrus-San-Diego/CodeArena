package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;

public interface JudgingService {
    void handleJob(JudgingJob job);

    void recoverExpiredAttempts();
}
