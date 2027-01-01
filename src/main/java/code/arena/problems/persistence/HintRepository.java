package code.arena.problems.persistence;

import code.arena.problems.domain.Hint;

import java.util.List;
import java.util.UUID;

public interface HintRepository {

    List<Hint> findByProblemId(UUID problemId);

    Hint save(Hint hint);
}
