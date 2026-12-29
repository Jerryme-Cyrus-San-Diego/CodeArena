package code.arena.problems.api;

import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemResponse;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/problems")
public interface ProblemController {

    @GetMapping
    List<ProblemResponse> browsePublished();

    @GetMapping("/{problemId}")
    ProblemResponse getPublishedProblem(@PathVariable UUID problemId);

    @PostMapping
    ProblemResponse proposeProblem(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody ProblemProposalRequest request);
}
