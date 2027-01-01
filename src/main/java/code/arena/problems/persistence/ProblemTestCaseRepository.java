package code.arena.problems.persistence;

import code.arena.problems.domain.ProblemTestCase;
import code.arena.problems.domain.TestCaseVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProblemTestCaseRepository extends JpaRepository<ProblemTestCase, UUID> {

    List<ProblemTestCase> findByProblemIdOrderByPositionAsc(UUID problemId);

    List<ProblemTestCase> findByProblemIdAndVisibilityOrderByPositionAsc(
            UUID problemId, TestCaseVisibility visibility);

    void deleteByProblemId(UUID problemId);
}
