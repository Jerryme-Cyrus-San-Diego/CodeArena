package code.arena.submissions.api;

import code.arena.auth.security.AccountPrincipal;
import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionDetailResponse;
import code.arena.submissions.api.dto.SubmissionHistoryResponse;
import code.arena.submissions.api.dto.SubmissionResponse;
import code.arena.submissions.application.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class SubmissionRestController implements SubmissionController {
    private final SubmissionService submissionService;

    public SubmissionRestController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @Override
    public ResponseEntity<SubmissionResponse> submit(
            AccountPrincipal principal,
            @Valid CreateSubmissionRequest request) {
        return ResponseEntity.accepted()
                .body(submissionService.submit(principal.getAccountId(), request));
    }

    @Override
    public SubmissionHistoryResponse getOwnHistory(AccountPrincipal principal, int page, int size) {
        return submissionService.getHistory(principal.getAccountId(), page, size);
    }

    @Override
    public SubmissionDetailResponse getOwnSubmission(AccountPrincipal principal, UUID submissionId) {
        return submissionService.getSubmission(principal.getAccountId(), submissionId);
    }
}
