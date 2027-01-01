package code.arena.judging.persistence;

import code.arena.judging.domain.TestCaseResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestCaseResultRepository extends JpaRepository<TestCaseResult, UUID> {

    List<TestCaseResult> findByJudgingAttemptIdOrderByCompletedAtAsc(UUID judgingAttemptId);
}
