package code.arena.community.api;

import code.arena.community.api.dto.CommentResponse;
import code.arena.community.api.dto.CreateCommentRequest;
import code.arena.community.api.dto.CreateSharedSolutionRequest;
import code.arena.community.api.dto.SharedSolutionResponse;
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

@RequestMapping("/api/v1/problems/{problemId}")
public interface CommunityController {

    @GetMapping("/comments")
    List<CommentResponse> getComments(@PathVariable UUID problemId);

    @PostMapping("/comments")
    CommentResponse addComment(
            @PathVariable UUID problemId,
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody CreateCommentRequest request);

    @GetMapping("/solutions")
    List<SharedSolutionResponse> getSolutions(
            @PathVariable UUID problemId,
            @AuthenticationPrincipal AccountPrincipal principal);

    @PostMapping("/solutions")
    SharedSolutionResponse shareSolution(
            @PathVariable UUID problemId,
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody CreateSharedSolutionRequest request);
}
