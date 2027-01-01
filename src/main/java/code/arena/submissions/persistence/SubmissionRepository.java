package code.arena.submissions.persistence;

import code.arena.submissions.domain.Submission;
import code.arena.submissions.domain.SubmissionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    Page<Submission> findByAuthorAccountIdOrderBySubmittedAtDesc(
            UUID authorAccountId, Pageable pageable);

    java.util.Optional<Submission> findByIdAndAuthorAccountId(UUID submissionId, UUID authorAccountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select submission from Submission submission where submission.id = :id")
    java.util.Optional<Submission> findByIdForUpdate(@Param("id") UUID id);

    java.util.List<Submission> findTop100ByStatusInAndLeaseExpiresAtBeforeOrderByLeaseExpiresAtAsc(
            java.util.Collection<SubmissionStatus> statuses, java.time.Instant now);
}
