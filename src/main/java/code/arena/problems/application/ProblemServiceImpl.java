package code.arena.problems.application;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.administration.domain.AuditRecord;
import code.arena.administration.persistence.AuditRecordRepository;
import code.arena.problems.api.dto.ProblemAuthorResponse;
import code.arena.problems.api.dto.ProblemBrowseResponse;
import code.arena.problems.api.dto.ProblemProposalRequest;
import code.arena.problems.api.dto.ProblemReviewRequest;
import code.arena.problems.api.dto.ProblemReviewResponse;
import code.arena.problems.api.dto.ProblemResponse;
import code.arena.problems.api.dto.ProblemTestCaseRequest;
import code.arena.problems.api.dto.ProblemTestCaseResponse;
import code.arena.problems.domain.Hint;
import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemDifficulty;
import code.arena.problems.domain.ProblemPublicationStatus;
import code.arena.problems.domain.ProblemReview;
import code.arena.problems.domain.ProblemReviewDecision;
import code.arena.problems.domain.ProblemTestCase;
import code.arena.problems.domain.TestCaseVisibility;
import code.arena.problems.persistence.HintRepository;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemReviewRepository;
import code.arena.problems.persistence.ProblemTestCaseRepository;
import code.arena.shared.exception.CodeArenaBaseException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ProblemServiceImpl implements ProblemService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ProblemRepository problemRepository;
    private final ProblemTestCaseRepository testCaseRepository;
    private final ProblemReviewRepository reviewRepository;
    private final HintRepository hintRepository;
    private final AccountRepository accountRepository;
    private final AuditRecordRepository auditRecordRepository;
    private final Clock clock;

    public ProblemServiceImpl(
            ProblemRepository problemRepository,
            ProblemTestCaseRepository testCaseRepository,
            ProblemReviewRepository reviewRepository,
            HintRepository hintRepository,
            AccountRepository accountRepository,
            AuditRecordRepository auditRecordRepository,
            Clock clock) {
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
        this.reviewRepository = reviewRepository;
        this.hintRepository = hintRepository;
        this.accountRepository = accountRepository;
        this.auditRecordRepository = auditRecordRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ProblemBrowseResponse browsePublished(int page, int size, String difficulty) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidProblemRequestException("Page must be non-negative and size must be between 1 and 100");
        }
        ProblemDifficulty selectedDifficulty = parseDifficulty(difficulty);
        Page<Problem> results = selectedDifficulty == null
                ? problemRepository.findByPublicationStatusOrderByTitleAscIdAsc(
                        ProblemPublicationStatus.PUBLISHED, PageRequest.of(page, size))
                : problemRepository.findByPublicationStatusAndDifficultyOrderByTitleAscIdAsc(
                        ProblemPublicationStatus.PUBLISHED, selectedDifficulty, PageRequest.of(page, size));
        List<ProblemResponse> items = results.getContent().stream().map(this::toPublicResponse).toList();
        return new ProblemBrowseResponse(
                items, results.getNumber(), results.getSize(), results.getTotalElements(), results.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public ProblemResponse getPublishedProblem(UUID problemId) {
        Problem problem = problemRepository.findById(problemId)
                .filter(candidate -> candidate.getPublicationStatus() == ProblemPublicationStatus.PUBLISHED)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
        return toPublicResponse(problem);
    }

    @Override
    @Transactional
    public ProblemAuthorResponse createDraft(UUID authorAccountId, ProblemProposalRequest request) {
        if (!accountRepository.existsById(authorAccountId)) {
            throw new ProblemAccountNotFoundException(authorAccountId);
        }
        Problem problem = new Problem(
                UUID.randomUUID(),
                authorAccountId,
                request.title().trim(),
                request.description(),
                request.inputFormat(),
                request.outputFormat(),
                request.constraints(),
                request.difficulty(),
                request.timeLimitMillis(),
                request.memoryLimitBytes());
        problemRepository.save(problem);
        replaceTestCases(problem.getId(), request);
        replaceHints(problem.getId(), request);
        return toAuthorResponse(problem);
    }

    @Override
    @Transactional
    public ProblemAuthorResponse updateDraft(
            UUID authorAccountId, UUID problemId, ProblemProposalRequest request) {
        Problem problem = findOwnedProblemForUpdate(authorAccountId, problemId);
        if (!problem.isEditableByAuthor()) {
            throw new InvalidProblemStateException("Only draft or rejected problems can be edited");
        }
        problem.updateContent(
                request.title().trim(),
                request.description(),
                request.inputFormat(),
                request.outputFormat(),
                request.constraints(),
                request.difficulty(),
                request.timeLimitMillis(),
                request.memoryLimitBytes());
        problemRepository.save(problem);
        replaceTestCases(problemId, request);
        replaceHints(problemId, request);
        return toAuthorResponse(problem);
    }

    @Override
    @Transactional(readOnly = true)
    public ProblemAuthorResponse getOwnProblem(UUID authorAccountId, UUID problemId) {
        return toAuthorResponse(findOwnedProblem(authorAccountId, problemId));
    }

    @Override
    @Transactional
    public ProblemAuthorResponse submitForReview(UUID authorAccountId, UUID problemId) {
        Problem problem = findOwnedProblemForUpdate(authorAccountId, problemId);
        if (!problem.isEditableByAuthor()) {
            throw new InvalidProblemStateException("Only draft or rejected problems can be submitted for review");
        }
        if (testCaseRepository.findByProblemIdAndVisibilityOrderByPositionAsc(
                problemId, TestCaseVisibility.SAMPLE).isEmpty()
                || testCaseRepository.findByProblemIdAndVisibilityOrderByPositionAsc(
                        problemId, TestCaseVisibility.HIDDEN).isEmpty()) {
            throw new InvalidProblemStateException("A problem needs sample and hidden test cases before review");
        }
        problem.submitForReview();
        problemRepository.save(problem);
        return toAuthorResponse(problem);
    }

    @Override
    @Transactional(readOnly = true)
    public ProblemAuthorResponse getForReview(UUID problemId) {
        Problem problem = problemRepository.findById(problemId)
                .filter(candidate -> candidate.getPublicationStatus() == ProblemPublicationStatus.PENDING_REVIEW)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
        return toAuthorResponse(problem);
    }

    @Override
    @Transactional
    public ProblemAuthorResponse review(
            UUID reviewerAccountId, UUID problemId, ProblemReviewRequest request) {
        Problem problem = problemRepository.findByIdForUpdate(problemId)
                .filter(candidate -> candidate.getPublicationStatus() == ProblemPublicationStatus.PENDING_REVIEW)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
        String feedback = request.feedback().trim();
        if (request.decision() == ProblemReviewDecision.REJECT && feedback.isBlank()) {
            throw new InvalidProblemRequestException("Rejection feedback is required");
        }

        problem.applyReview(request.decision());
        problemRepository.save(problem);
        reviewRepository.save(new ProblemReview(
                UUID.randomUUID(), problemId, reviewerAccountId, request.decision(), feedback, Instant.now(clock)));
        recordAudit(
                reviewerAccountId,
                request.decision() == ProblemReviewDecision.APPROVE ? "PROBLEM_APPROVED" : "PROBLEM_REJECTED",
                problemId,
                feedback.isBlank() ? "Problem approved." : feedback);
        return toAuthorResponse(problem);
    }

    @Override
    @Transactional
    public ProblemAuthorResponse archive(UUID reviewerAccountId, UUID problemId) {
        Problem problem = problemRepository.findByIdForUpdate(problemId)
                .filter(candidate -> candidate.getPublicationStatus() == ProblemPublicationStatus.PUBLISHED)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
        problem.archive();
        problemRepository.save(problem);
        recordAudit(reviewerAccountId, "PROBLEM_ARCHIVED", problemId, "Published problem archived.");
        return toAuthorResponse(problem);
    }

    private Problem findOwnedProblem(UUID authorAccountId, UUID problemId) {
        return problemRepository.findByIdAndAuthorAccountId(problemId, authorAccountId)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
    }

    private Problem findOwnedProblemForUpdate(UUID authorAccountId, UUID problemId) {
        return problemRepository.findOwnedByIdForUpdate(problemId, authorAccountId)
                .orElseThrow(() -> new ProblemNotFoundException(problemId));
    }

    private void replaceTestCases(UUID problemId, ProblemProposalRequest request) {
        testCaseRepository.deleteByProblemId(problemId);
        testCaseRepository.flush();
        int position = 0;
        for (ProblemTestCaseRequest sample : request.samples()) {
            testCaseRepository.save(new ProblemTestCase(
                    UUID.randomUUID(), problemId, position++, TestCaseVisibility.SAMPLE,
                    sample.input(), sample.expectedOutput()));
        }
        position = 0;
        for (ProblemTestCaseRequest hiddenCase : request.hiddenTestCases()) {
            testCaseRepository.save(new ProblemTestCase(
                    UUID.randomUUID(), problemId, position++, TestCaseVisibility.HIDDEN,
                    hiddenCase.input(), hiddenCase.expectedOutput()));
        }
    }

    private void replaceHints(UUID problemId, ProblemProposalRequest request) {
        hintRepository.deleteByProblemId(problemId);
        hintRepository.flush();
        for (int position = 0; position < request.hints().size(); position++) {
            hintRepository.save(new Hint(
                    UUID.randomUUID(), problemId, position, request.hints().get(position).trim()));
        }
    }

    private void recordAudit(UUID actorAccountId, String action, UUID problemId, String reason) {
        Account actor = accountRepository.findById(actorAccountId)
                .orElseThrow(() -> new ProblemAccountNotFoundException(actorAccountId));
        auditRecordRepository.save(new AuditRecord(
                actor, action, "PROBLEM", problemId.toString(), reason, Instant.now(clock)));
    }

    private ProblemResponse toPublicResponse(Problem problem) {
        List<ProblemTestCaseResponse> samples = testCaseRepository
                .findByProblemIdAndVisibilityOrderByPositionAsc(problem.getId(), TestCaseVisibility.SAMPLE)
                .stream().map(testCase -> new ProblemTestCaseResponse(
                        testCase.getInput(), testCase.getExpectedOutput()))
                .toList();
        List<String> hints = hintRepository.findByProblemIdOrderByPositionAsc(problem.getId())
                .stream().map(Hint::getContent).toList();
        return new ProblemResponse(
                problem.getId(),
                problem.getAuthorAccountId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getInputFormat(),
                problem.getOutputFormat(),
                problem.getConstraints(),
                problem.getDifficulty(),
                problem.getSupportedLanguage(),
                problem.getTimeLimitMillis(),
                problem.getMemoryLimitBytes(),
                samples,
                hints);
    }

    private ProblemAuthorResponse toAuthorResponse(Problem problem) {
        List<ProblemTestCaseResponse> samples = new java.util.ArrayList<>();
        List<ProblemTestCaseResponse> hiddenCases = new java.util.ArrayList<>();
        for (ProblemTestCase testCase : testCaseRepository.findByProblemIdOrderByPositionAsc(problem.getId())) {
            ProblemTestCaseResponse response = new ProblemTestCaseResponse(
                    testCase.getInput(), testCase.getExpectedOutput());
            if (testCase.getVisibility() == TestCaseVisibility.SAMPLE) {
                samples.add(response);
            } else {
                hiddenCases.add(response);
            }
        }
        List<String> hints = hintRepository.findByProblemIdOrderByPositionAsc(problem.getId())
                .stream().map(Hint::getContent).toList();
        List<ProblemReviewResponse> reviews = reviewRepository.findByProblemIdOrderByCreatedAtAsc(problem.getId())
                .stream().map(review -> new ProblemReviewResponse(
                        review.getReviewerAccountId(),
                        review.getDecision(),
                        review.getFeedback(),
                        review.getCreatedAt()))
                .toList();
        return new ProblemAuthorResponse(
                problem.getId(),
                problem.getAuthorAccountId(),
                problem.getPublicationStatus(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getInputFormat(),
                problem.getOutputFormat(),
                problem.getConstraints(),
                problem.getDifficulty(),
                problem.getSupportedLanguage(),
                problem.getTimeLimitMillis(),
                problem.getMemoryLimitBytes(),
                samples,
                hiddenCases,
                hints,
                reviews);
    }

    private static ProblemDifficulty parseDifficulty(String difficulty) {
        if (difficulty == null || difficulty.isBlank()) {
            return null;
        }
        try {
            return ProblemDifficulty.valueOf(difficulty.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidProblemRequestException("Difficulty must be EASY, MEDIUM, or HARD");
        }
    }

    public static class ProblemNotFoundException extends CodeArenaBaseException {
        public ProblemNotFoundException(UUID problemId) {
            super("Problem does not exist or is not available: " + problemId, HttpStatus.NOT_FOUND);
        }
    }

    public static class ProblemAccountNotFoundException extends CodeArenaBaseException {
        public ProblemAccountNotFoundException(UUID accountId) {
            super("Account does not exist: " + accountId, HttpStatus.NOT_FOUND);
        }
    }

    public static class InvalidProblemStateException extends CodeArenaBaseException {
        public InvalidProblemStateException(String message) {
            super(message, HttpStatus.CONFLICT);
        }
    }

    public static class InvalidProblemRequestException extends CodeArenaBaseException {
        public InvalidProblemRequestException(String message) {
            super(message, HttpStatus.BAD_REQUEST);
        }
    }
}
