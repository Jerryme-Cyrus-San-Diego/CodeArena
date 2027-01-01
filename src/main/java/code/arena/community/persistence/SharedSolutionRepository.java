package code.arena.community.persistence;

import code.arena.community.domain.SharedSolution;

import java.util.List;
import java.util.UUID;

public interface SharedSolutionRepository {

    List<SharedSolution> findByProblemId(UUID problemId);

    SharedSolution save(SharedSolution solution);
}
