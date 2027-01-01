package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.persistence.JudgingAttemptRepository;
import code.arena.judging.persistence.TestCaseResultRepository;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemTestCaseRepository;
import code.arena.submissions.domain.Submission;
import code.arena.submissions.domain.SubmissionLanguage;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import code.arena.submissions.persistence.SubmissionRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    private static JudgingStateService service(
            SubmissionRepository submissions,
            JudgingAttemptRepository attempts) {
        return new JudgingStateService(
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
}
