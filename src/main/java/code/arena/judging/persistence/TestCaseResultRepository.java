package code.arena.judging.persistence;

import code.arena.judging.domain.TestCaseResult;

import java.util.List;
import java.util.UUID;

public interface TestCaseResultRepository {

    List<TestCaseResult> findByJudgingAttemptId(UUID judgingAttemptId);

    TestCaseResult save(TestCaseResult result);
}
