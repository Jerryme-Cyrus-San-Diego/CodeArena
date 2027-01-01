package code.arena.judging.persistence;

import code.arena.judging.domain.JudgingAttempt;

import java.util.List;
import java.util.UUID;

public interface JudgingAttemptRepository {

    List<JudgingAttempt> findBySubmissionId(UUID submissionId);

    JudgingAttempt save(JudgingAttempt attempt);
}
