package code.arena.problems.api;

import code.arena.auth.security.AccountPrincipal;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemReviewRequest;
import code.arena.problems.application.ProblemService;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ProblemReviewRestController implements ProblemReviewController {

    private final ProblemService problemService;

    public ProblemReviewRestController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @Override
    public ProblemAuthorResponse getForReview(AccountPrincipal principal, UUID problemId) {
        return problemService.getForReview(problemId);
    }

    @Override
    public ProblemAuthorResponse review(
            AccountPrincipal principal, UUID problemId, ProblemReviewRequest request) {
        return problemService.review(principal.getAccountId(), problemId, request);
    }

    @Override
    public ProblemAuthorResponse archive(AccountPrincipal principal, UUID problemId) {
        return problemService.archive(principal.getAccountId(), problemId);
    }
}
