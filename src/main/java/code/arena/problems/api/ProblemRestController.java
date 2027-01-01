package code.arena.problems.api;

import code.arena.auth.security.AccountPrincipal;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemBrowseResponse;
import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemResponse;
import code.arena.problems.application.ProblemService;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ProblemRestController implements ProblemController {

    private final ProblemService problemService;

    public ProblemRestController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @Override
    public ProblemBrowseResponse browsePublished(int page, int size, String difficulty) {
        return problemService.browsePublished(page, size, difficulty);
    }

    @Override
    public ProblemResponse getPublishedProblem(UUID problemId) {
        return problemService.getPublishedProblem(problemId);
    }

    @Override
    public ProblemAuthorResponse createDraft(
            AccountPrincipal principal, ProblemProposalRequest request) {
        return problemService.createDraft(principal.getAccountId(), request);
    }

    @Override
    public ProblemAuthorResponse updateDraft(
            AccountPrincipal principal, UUID problemId, ProblemProposalRequest request) {
        return problemService.updateDraft(principal.getAccountId(), problemId, request);
    }

    @Override
    public ProblemAuthorResponse getOwnProblem(AccountPrincipal principal, UUID problemId) {
        return problemService.getOwnProblem(principal.getAccountId(), problemId);
    }

    @Override
    public ProblemAuthorResponse submitForReview(AccountPrincipal principal, UUID problemId) {
        return problemService.submitForReview(principal.getAccountId(), problemId);
    }
}
