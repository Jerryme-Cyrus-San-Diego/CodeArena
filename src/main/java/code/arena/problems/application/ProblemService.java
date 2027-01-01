package code.arena.problems.application;

import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemBrowseResponse;
import code.arena.problems.api.dto.ProblemReviewRequest;
import code.arena.problems.api.dto.ProblemResponse;

import java.util.UUID;

public interface ProblemService {

    ProblemBrowseResponse browsePublished(int page, int size, String difficulty);

    ProblemResponse getPublishedProblem(UUID problemId);

    ProblemAuthorResponse createDraft(UUID authorAccountId, ProblemProposalRequest request);

    ProblemAuthorResponse updateDraft(
            UUID authorAccountId, UUID problemId, ProblemProposalRequest request);

    ProblemAuthorResponse getOwnProblem(UUID authorAccountId, UUID problemId);

    ProblemAuthorResponse submitForReview(UUID authorAccountId, UUID problemId);

    ProblemAuthorResponse getForReview(UUID problemId);

    ProblemAuthorResponse review(
            UUID reviewerAccountId, UUID problemId, ProblemReviewRequest request);

    ProblemAuthorResponse archive(UUID reviewerAccountId, UUID problemId);
}
