package code.arena.problems.persistence;

import code.arena.problems.domain.Problem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProblemRepository {

    Optional<Problem> findById(UUID problemId);

    List<Problem> findPublished();

    Problem save(Problem problem);
}
