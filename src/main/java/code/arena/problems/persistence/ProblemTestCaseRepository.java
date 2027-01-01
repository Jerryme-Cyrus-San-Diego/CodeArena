package code.arena.problems.persistence;

import code.arena.problems.domain.ProblemTestCase;

import java.util.List;
import java.util.UUID;

public interface ProblemTestCaseRepository {

    List<ProblemTestCase> findByProblemId(UUID problemId);

    ProblemTestCase save(ProblemTestCase testCase);
}
