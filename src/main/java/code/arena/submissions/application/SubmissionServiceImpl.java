package code.arena.submissions.application;

import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemPublicationStatus;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.shared.exception.CodeArenaBaseException;
import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionDetailResponse;
import code.arena.submissions.api.dto.SubmissionHistoryResponse;
import code.arena.submissions.api.dto.SubmissionResponse;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.domain.Submission;
import code.arena.submissions.domain.SubmissionLanguage;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import code.arena.submissions.persistence.SubmissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class SubmissionServiceImpl implements SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final JudgingOutboxRepository outboxRepository;
    private final ProblemRepository problemRepository;
    private final Clock clock;
    private final int maxSourceBytes;

    public SubmissionServiceImpl(
            SubmissionRepository submissionRepository,
            JudgingOutboxRepository outboxRepository,
            ProblemRepository problemRepository,
            Clock clock,
            @Value("${codearena.submissions.max-source-bytes:131072}") int maxSourceBytes) {
        this.submissionRepository = submissionRepository;
        this.outboxRepository = outboxRepository;
        this.problemRepository = problemRepository;
        this.clock = clock;
        this.maxSourceBytes = maxSourceBytes;
    }

    @Override
    @Transactional
    public SubmissionResponse submit(UUID accountId, CreateSubmissionRequest request) {
        if (request.sourceCode().getBytes(StandardCharsets.UTF_8).length > maxSourceBytes) {
            throw new InvalidSubmissionRequestException("Source code exceeds the configured size limit");
        }
        Problem problem = problemRepository.findById(request.problemId())
                .filter(candidate -> candidate.getPublicationStatus() == ProblemPublicationStatus.PUBLISHED)
                .orElseThrow(ProblemNotFoundException::new);
        if (!"JAVA".equals(request.language())) {
            throw new InvalidSubmissionRequestException("Only JAVA submissions are currently supported");
        }

        Instant submittedAt = clock.instant();
        Submission submission = new Submission(
                UUID.randomUUID(),
                accountId,
                problem.getId(),
                request.sourceCode(),
                SubmissionLanguage.JAVA,
                submittedAt);
        submissionRepository.save(submission);
        outboxRepository.save(new JudgingOutboxEvent(submission.getId(), submission.getDispatchVersion(), submittedAt));
        return toResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionHistoryResponse getHistory(UUID accountId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidSubmissionRequestException("Page must be nonnegative and size must be between 1 and 100");
        }
        Page<Submission> submissions = submissionRepository.findByAuthorAccountIdOrderBySubmittedAtDesc(
                accountId, PageRequest.of(page, size));
        return new SubmissionHistoryResponse(
                submissions.getContent().stream().map(SubmissionServiceImpl::toResponse).toList(),
                submissions.getNumber(),
                submissions.getSize(),
                submissions.getTotalElements(),
                submissions.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionDetailResponse getSubmission(UUID accountId, UUID submissionId) {
        Submission submission = submissionRepository.findByIdAndAuthorAccountId(submissionId, accountId)
                .orElseThrow(SubmissionNotFoundException::new);
        return new SubmissionDetailResponse(
                submission.getId(),
                submission.getProblemId(),
                submission.getLanguage(),
                submission.getSourceCode(),
                submission.getSubmittedAt(),
                submission.getStatus(),
                submission.getVerdict(),
                submission.getExecutionTimeMillis(),
                submission.getMemoryUsedBytes());
    }

    private static SubmissionResponse toResponse(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getProblemId(),
                submission.getLanguage(),
                submission.getSubmittedAt(),
                submission.getStatus(),
                submission.getVerdict(),
                submission.getExecutionTimeMillis(),
                submission.getMemoryUsedBytes());
    }

    public static class ProblemNotFoundException extends CodeArenaBaseException {
        public ProblemNotFoundException() {
            super("Published problem was not found", HttpStatus.NOT_FOUND);
        }
    }

    public static class SubmissionNotFoundException extends CodeArenaBaseException {
        public SubmissionNotFoundException() {
            super("Submission was not found", HttpStatus.NOT_FOUND);
        }
    }

    public static class InvalidSubmissionRequestException extends CodeArenaBaseException {
        public InvalidSubmissionRequestException(String message) {
            super(message, HttpStatus.BAD_REQUEST);
        }
    }
}
