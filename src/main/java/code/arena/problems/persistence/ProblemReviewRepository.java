package code.arena.problems.persistence;

import code.arena.problems.domain.ProblemReview;

import java.util.List;
import java.util.UUID;

public interface ProblemReviewRepository {

    List<ProblemReview> findByProblemId(UUID problemId);

    ProblemReview save(ProblemReview review);
}
