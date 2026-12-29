package code.arena.contests.api;

import code.arena.contests.api.dto.ContestResponse;
import code.arena.contests.api.dto.CreateContestRequest;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/contests")
public interface ContestController {

    @GetMapping
    List<ContestResponse> browsePublished();

    @GetMapping("/{contestId}")
    ContestResponse getContest(@PathVariable UUID contestId);

    @PostMapping
    @PreAuthorize("hasAuthority('CONTEST_MANAGEMENT')")
    ContestResponse createContest(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody CreateContestRequest request);
}
