package code.arena.submissions.application;

import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionResponse;

import java.util.List;
import java.util.UUID;

public interface SubmissionService {

    SubmissionResponse submit(UUID authorAccountId, CreateSubmissionRequest request);

    List<SubmissionResponse> getHistory(UUID authorAccountId);

    SubmissionResponse getSubmission(UUID authorAccountId, UUID submissionId);
}
