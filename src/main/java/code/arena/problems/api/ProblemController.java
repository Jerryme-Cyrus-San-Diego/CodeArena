package code.arena.problems.api;

import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemBrowseResponse;
import code.arena.problems.api.dto.ProblemResponse;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@RequestMapping("/api/v1/problems")
public interface ProblemController {

    @GetMapping
    ProblemBrowseResponse browsePublished(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String difficulty);

    @GetMapping("/{problemId}")
    ProblemResponse getPublishedProblem(@PathVariable UUID problemId);

    @PostMapping
    ProblemAuthorResponse createDraft(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody ProblemProposalRequest request);

    @PutMapping("/{problemId}")
    ProblemAuthorResponse updateDraft(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId,
            @Valid @RequestBody ProblemProposalRequest request);

    @GetMapping("/mine/{problemId}")
    ProblemAuthorResponse getOwnProblem(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId);

    @PostMapping("/{problemId}/submit-for-review")
    ProblemAuthorResponse submitForReview(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId);
}
