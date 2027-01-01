package code.arena.submissions.application;

import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemDifficulty;
import code.arena.problems.domain.ProblemPublicationStatus;
import code.arena.problems.domain.ProblemReviewDecision;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.domain.Submission;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import code.arena.submissions.persistence.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SubmissionServiceImplTests {
    private final SubmissionRepository submissionRepository = mock(SubmissionRepository.class);
    private final JudgingOutboxRepository outboxRepository = mock(JudgingOutboxRepository.class);
    private final ProblemRepository problemRepository = mock(ProblemRepository.class);
    private final UUID problemId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final SubmissionServiceImpl service = new SubmissionServiceImpl(
            submissionRepository,
            outboxRepository,
            problemRepository,
            Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
            3);
    private Problem publishedProblem;

    @BeforeEach
    void setUp() {
        publishedProblem = new Problem(
                problemId, UUID.randomUUID(), "Test", "Description", "Input", "Output",
                "Constraints", ProblemDifficulty.EASY, 1000, 1024);
        publishedProblem.submitForReview();
        publishedProblem.applyReview(ProblemReviewDecision.APPROVE);
    }

    @Test
    void countsUtf8BytesAndRejectsOversizedSourceBeforeDatabaseAccess() {
        assertThrows(SubmissionServiceImpl.InvalidSubmissionRequestException.class,
                () -> service.submit(accountId, new CreateSubmissionRequest(problemId, "éé", "JAVA")));

        verify(problemRepository, never()).findById(any());
        verify(submissionRepository, never()).save(any(Submission.class));
        verify(outboxRepository, never()).save(any());
    }

    @Test
    void persistsAcceptedSubmissionAndOutboxEventTogetherForPublishedProblems() {
        when(problemRepository.findById(problemId)).thenReturn(Optional.of(publishedProblem));

        service.submit(accountId, new CreateSubmissionRequest(problemId, "abc", "JAVA"));
        service.submit(accountId, new CreateSubmissionRequest(problemId, "é", "JAVA"));

        verify(submissionRepository, org.mockito.Mockito.times(2)).save(any(Submission.class));
        verify(outboxRepository, org.mockito.Mockito.times(2)).save(any());
    }

    @Test
    void rejectsDraftProblemsAndUnsupportedLanguages() {
        Problem draft = new Problem(
                problemId, UUID.randomUUID(), "Test", "Description", "Input", "Output",
                "Constraints", ProblemDifficulty.EASY, 1000, 1024);
        when(problemRepository.findById(problemId)).thenReturn(Optional.of(draft));

        assertThrows(SubmissionServiceImpl.ProblemNotFoundException.class,
                () -> service.submit(accountId, new CreateSubmissionRequest(problemId, "x", "JAVA")));

        when(problemRepository.findById(problemId)).thenReturn(Optional.of(publishedProblem));
        assertThrows(SubmissionServiceImpl.InvalidSubmissionRequestException.class,
                () -> service.submit(accountId, new CreateSubmissionRequest(problemId, "x", "PYTHON")));

        verify(submissionRepository, never()).save(any(Submission.class));
        verify(outboxRepository, never()).save(any());
    }
}
