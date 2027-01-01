package code.arena.submissions.application;

import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionDetailResponse;
import code.arena.submissions.api.dto.SubmissionHistoryResponse;
import code.arena.submissions.api.dto.SubmissionResponse;

import java.util.UUID;

public interface SubmissionService {

    SubmissionResponse submit(UUID authorAccountId, CreateSubmissionRequest request);

    SubmissionHistoryResponse getHistory(UUID authorAccountId, int page, int size);

    SubmissionDetailResponse getSubmission(UUID authorAccountId, UUID submissionId);
}
