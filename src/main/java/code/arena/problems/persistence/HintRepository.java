package code.arena.problems.persistence;

import code.arena.problems.domain.Hint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HintRepository extends JpaRepository<Hint, UUID> {

    List<Hint> findByProblemIdOrderByPositionAsc(UUID problemId);

    void deleteByProblemId(UUID problemId);
}
