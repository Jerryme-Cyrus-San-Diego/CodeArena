package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.domain.JudgingAttempt;
import code.arena.judging.persistence.JudgingAttemptRepository;
import code.arena.judging.persistence.TestCaseResultRepository;
import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemDifficulty;
import code.arena.problems.domain.ProblemTestCase;
import code.arena.problems.domain.TestCaseVisibility;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemTestCaseRepository;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.domain.Submission;
import code.arena.submissions.domain.SubmissionLanguage;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import code.arena.submissions.persistence.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JudgingStateServiceTests {

    @Test
    void ignoresDuplicateOrStaleDispatchVersionsWithoutCreatingAttempts() {
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        JudgingAttemptRepository attempts = mock(JudgingAttemptRepository.class);
        Submission submission = new Submission(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "class Main {}", SubmissionLanguage.JAVA,
                Instant.parse("2026-01-01T00:00:00Z"));
        when(submissions.findByIdForUpdate(submission.getId())).thenReturn(Optional.of(submission));
        JudgingStateService service = service(submissions, attempts);

        Optional<JudgingWorkItem> claim = service.claim(new JudgingJob(1, submission.getId(), 2));

        assertFalse(claim.isPresent());
        assertEquals("QUEUED", submission.getStatus().name());
        verify(attempts, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsUnsupportedMessageSchemaBeforeDatabaseAccess() {
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        JudgingStateService service = service(submissions, mock(JudgingAttemptRepository.class));

        assertThrows(IllegalArgumentException.class,
                () -> service.claim(new JudgingJob(2, UUID.randomUUID(), 1)));

        verify(submissions, never()).findByIdForUpdate(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void requeuesInfrastructureFailureWithANewDispatchVersion() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        UUID submissionId = UUID.randomUUID();
        Submission submission = new Submission(
                submissionId, UUID.randomUUID(), UUID.randomUUID(), "class Main {}", SubmissionLanguage.JAVA, now);
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        JudgingAttemptRepository attempts = mock(JudgingAttemptRepository.class);
        JudgingOutboxRepository outbox = mock(JudgingOutboxRepository.class);
        ProblemRepository problems = mock(ProblemRepository.class);
        ProblemTestCaseRepository testCases = mock(ProblemTestCaseRepository.class);
        AtomicReference<JudgingAttempt> storedAttempt = new AtomicReference<>();
        when(submissions.findByIdForUpdate(submissionId)).thenReturn(Optional.of(submission));
        when(attempts.countBySubmissionId(submissionId)).thenReturn(0L);
        when(attempts.save(any(JudgingAttempt.class))).thenAnswer(invocation -> {
            JudgingAttempt attempt = invocation.getArgument(0);
            storedAttempt.set(attempt);
            return attempt;
        });
        when(problems.findById(submission.getProblemId())).thenReturn(Optional.of(problem(submission)));
        when(testCases.findByProblemIdOrderByPositionAsc(submission.getProblemId()))
                .thenReturn(java.util.List.of(testCase(submission)));
        when(attempts.findById(any(UUID.class))).thenAnswer(invocation ->
                Optional.ofNullable(storedAttempt.get()));
        JudgingStateService service = service(
                submissions, attempts, mock(TestCaseResultRepository.class), outbox, problems, testCases,
                Clock.fixed(now, ZoneOffset.UTC), 3, 1000);

        JudgingWorkItem workItem = service.claim(new JudgingJob(1, submissionId, 1)).orElseThrow();
        service.retryOrFail(workItem);

        assertEquals("QUEUED", submission.getStatus().name());
        assertEquals(2, submission.getDispatchVersion());
        assertEquals("FAILED", storedAttempt.get().getStatus().name());
        ArgumentCaptor<JudgingOutboxEvent> event = ArgumentCaptor.forClass(JudgingOutboxEvent.class);
        verify(outbox).save(event.capture());
        assertEquals(submissionId, event.getValue().getSubmissionId());
        assertEquals(2, event.getValue().getDispatchVersion());
    }

    @Test
    void recoversExpiredLeaseAndRequeuesUntilAttemptLimit() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        UUID submissionId = UUID.randomUUID();
        Submission submission = new Submission(
                submissionId, UUID.randomUUID(), UUID.randomUUID(), "class Main {}", SubmissionLanguage.JAVA, now);
        submission.beginAttempt(1, now.minusMillis(1));
        JudgingAttempt attempt = new JudgingAttempt(UUID.randomUUID(), submissionId, 1, now.minusSeconds(1));
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        JudgingAttemptRepository attempts = mock(JudgingAttemptRepository.class);
        JudgingOutboxRepository outbox = mock(JudgingOutboxRepository.class);
        when(submissions.findTop100ByStatusInAndLeaseExpiresAtBeforeOrderByLeaseExpiresAtAsc(
                any(), eq(now))).thenReturn(java.util.List.of(submission));
        when(submissions.findByIdForUpdate(submissionId)).thenReturn(Optional.of(submission));
        when(attempts.findBySubmissionIdOrderByAttemptNumberAsc(submissionId))
                .thenReturn(java.util.List.of(attempt));
        when(attempts.countBySubmissionId(submissionId)).thenReturn(1L);
        JudgingStateService service = service(
                submissions, attempts, mock(TestCaseResultRepository.class), outbox,
                mock(ProblemRepository.class), mock(ProblemTestCaseRepository.class),
                Clock.fixed(now, ZoneOffset.UTC), 3, 1000);

        service.recoverExpiredAttempts();

        assertEquals("QUEUED", submission.getStatus().name());
        assertEquals(2, submission.getDispatchVersion());
        assertEquals("FAILED", attempt.getStatus().name());
        ArgumentCaptor<JudgingOutboxEvent> event = ArgumentCaptor.forClass(JudgingOutboxEvent.class);
        verify(outbox).save(event.capture());
        assertEquals(2, event.getValue().getDispatchVersion());
    }

    @Test
    void failsInternallyInsteadOfRetryingAfterAttemptLimit() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        UUID submissionId = UUID.randomUUID();
        Submission submission = new Submission(
                submissionId, UUID.randomUUID(), UUID.randomUUID(), "class Main {}", SubmissionLanguage.JAVA, now);
        submission.beginAttempt(1, now.minusMillis(1));
        JudgingAttempt attempt = new JudgingAttempt(UUID.randomUUID(), submissionId, 1, now.minusSeconds(1));
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        JudgingAttemptRepository attempts = mock(JudgingAttemptRepository.class);
        JudgingOutboxRepository outbox = mock(JudgingOutboxRepository.class);
        when(submissions.findTop100ByStatusInAndLeaseExpiresAtBeforeOrderByLeaseExpiresAtAsc(
                any(), eq(now))).thenReturn(java.util.List.of(submission));
        when(submissions.findByIdForUpdate(submissionId)).thenReturn(Optional.of(submission));
        when(attempts.findBySubmissionIdOrderByAttemptNumberAsc(submissionId))
                .thenReturn(java.util.List.of(attempt));
        when(attempts.countBySubmissionId(submissionId)).thenReturn(1L);
        JudgingStateService service = service(
                submissions, attempts, mock(TestCaseResultRepository.class), outbox,
                mock(ProblemRepository.class), mock(ProblemTestCaseRepository.class),
                Clock.fixed(now, ZoneOffset.UTC), 1, 1000);

        service.recoverExpiredAttempts();

        assertEquals("FAILED", submission.getStatus().name());
        assertEquals("INTERNAL_ERROR", submission.getVerdict().name());
        verify(outbox, never()).save(any(JudgingOutboxEvent.class));
    }

    private static JudgingStateService service(
            SubmissionRepository submissions,
            JudgingAttemptRepository attempts) {
        return service(
                submissions,
                attempts,
                mock(TestCaseResultRepository.class),
                mock(JudgingOutboxRepository.class),
                mock(ProblemRepository.class),
                mock(ProblemTestCaseRepository.class),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                3,
                1000);
    }

    private static JudgingStateService service(
            SubmissionRepository submissions,
            JudgingAttemptRepository attempts,
            TestCaseResultRepository results,
            JudgingOutboxRepository outbox,
            ProblemRepository problems,
            ProblemTestCaseRepository testCases,
            Clock clock,
            int maxAttempts,
            long leaseMillis) {
        return new JudgingStateService(
                submissions, attempts, results, outbox, problems, testCases, clock, maxAttempts, leaseMillis);
    }

    private static Problem problem(Submission submission) {
        return new Problem(
                submission.getProblemId(), submission.getAuthorAccountId(), "Pair sum", "Find a pair",
                "n and target", "indices", "One solution", ProblemDifficulty.EASY, 2000, 268_435_456);
    }

    private static ProblemTestCase testCase(Submission submission) {
        return new ProblemTestCase(
                UUID.randomUUID(), submission.getProblemId(), 0, TestCaseVisibility.SAMPLE, "2 9\n2 7", "0 1");
    }
}
