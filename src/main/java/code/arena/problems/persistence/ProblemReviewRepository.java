package code.arena.problems.persistence;

import code.arena.problems.domain.ProblemReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProblemReviewRepository extends JpaRepository<ProblemReview, UUID> {

    List<ProblemReview> findByProblemIdOrderByCreatedAtAsc(UUID problemId);
}
