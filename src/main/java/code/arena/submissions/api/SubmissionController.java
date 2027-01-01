package code.arena.submissions.api;

import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionDetailResponse;
import code.arena.submissions.api.dto.SubmissionHistoryResponse;
import code.arena.submissions.api.dto.SubmissionResponse;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@RequestMapping("/api/v1/submissions")
public interface SubmissionController {

    @PostMapping
    org.springframework.http.ResponseEntity<SubmissionResponse> submit(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody CreateSubmissionRequest request);

    @GetMapping
    SubmissionHistoryResponse getOwnHistory(
            @AuthenticationPrincipal AccountPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size);

    @GetMapping("/{submissionId}")
    SubmissionDetailResponse getOwnSubmission(
            @AuthenticationPrincipal AccountPrincipal principal,
            @PathVariable UUID submissionId);
}
