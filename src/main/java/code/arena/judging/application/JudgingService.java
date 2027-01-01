package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.api.dto.JudgingResult;

public interface JudgingService {

    void enqueue(JudgingJob job);

    void handleResult(JudgingResult result);
}
