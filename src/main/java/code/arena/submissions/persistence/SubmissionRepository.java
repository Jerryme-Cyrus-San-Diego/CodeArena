package code.arena.submissions.persistence;

import code.arena.submissions.domain.Submission;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubmissionRepository {

    Optional<Submission> findById(UUID submissionId);

    List<Submission> findByAuthorAccountId(UUID accountId);

    Submission save(Submission submission);
}
