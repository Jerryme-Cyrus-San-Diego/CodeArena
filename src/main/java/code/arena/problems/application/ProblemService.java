package code.arena.problems.application;

import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemResponse;

import java.util.List;
import java.util.UUID;

public interface ProblemService {

    List<ProblemResponse> browsePublished();

    ProblemResponse getPublishedProblem(UUID problemId);

    ProblemResponse proposeProblem(UUID authorAccountId, ProblemProposalRequest request);
}
