package code.arena.problems.api;

import code.arena.auth.security.AccountPrincipal;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemReviewRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@RequestMapping("/api/v1/admin/problems")
public interface ProblemReviewController {

    @GetMapping("/{problemId}")
    @PreAuthorize("hasAuthority('PROBLEM_REVIEW')")
    ProblemAuthorResponse getForReview(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId);

    @PostMapping("/{problemId}/reviews")
    @PreAuthorize("hasAuthority('PROBLEM_REVIEW')")
    ProblemAuthorResponse review(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId,
            @Valid @RequestBody ProblemReviewRequest request);

    @PostMapping("/{problemId}/archive")
    @PreAuthorize("hasAuthority('PROBLEM_REVIEW')")
    ProblemAuthorResponse archive(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID problemId);
}
