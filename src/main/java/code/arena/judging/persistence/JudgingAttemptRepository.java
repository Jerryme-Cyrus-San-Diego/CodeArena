package code.arena.judging.persistence;

import code.arena.judging.domain.JudgingAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JudgingAttemptRepository extends JpaRepository<JudgingAttempt, UUID> {

    List<JudgingAttempt> findBySubmissionIdOrderByAttemptNumberAsc(UUID submissionId);

    long countBySubmissionId(UUID submissionId);
}
