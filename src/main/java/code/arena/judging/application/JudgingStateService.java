package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.domain.JudgingAttempt;
import code.arena.judging.domain.TestCaseResult;
import code.arena.judging.domain.TestCaseVerdict;
import code.arena.judging.persistence.JudgingAttemptRepository;
import code.arena.judging.persistence.TestCaseResultRepository;
import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemTestCase;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemTestCaseRepository;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.domain.Submission;
import code.arena.submissions.domain.SubmissionStatus;
import code.arena.submissions.domain.SubmissionVerdict;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import code.arena.submissions.persistence.SubmissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JudgingStateService {
    private final SubmissionRepository submissionRepository;
    private final JudgingAttemptRepository attemptRepository;
    private final TestCaseResultRepository testCaseResultRepository;
    private final JudgingOutboxRepository outboxRepository;
    private final ProblemRepository problemRepository;
    private final ProblemTestCaseRepository testCaseRepository;
    private final Clock clock;
    private final int maxAttempts;
    private final long leaseMillis;

    public JudgingStateService(
            SubmissionRepository submissionRepository,
            JudgingAttemptRepository attemptRepository,
            TestCaseResultRepository testCaseResultRepository,
            JudgingOutboxRepository outboxRepository,
            ProblemRepository problemRepository,
            ProblemTestCaseRepository testCaseRepository,
            Clock clock,
            @Value("${codearena.judging.max-attempts:3}") int maxAttempts,
            @Value("${codearena.judging.lease-millis:120000}") long leaseMillis) {
        this.submissionRepository = submissionRepository;
        this.attemptRepository = attemptRepository;
        this.testCaseResultRepository = testCaseResultRepository;
        this.outboxRepository = outboxRepository;
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
        this.clock = clock;
        this.maxAttempts = maxAttempts;
        this.leaseMillis = leaseMillis;
    }

    @Transactional
    public Optional<JudgingWorkItem> claim(JudgingJob job) {
        if (job.schemaVersion() != 1) {
            throw new IllegalArgumentException("Unsupported judging job schema version");
        }
        Optional<Submission> candidate = submissionRepository.findByIdForUpdate(job.submissionId());
        if (candidate.isEmpty()) {
            return Optional.empty();
        }
        Submission submission = candidate.get();
        if (job.dispatchVersion() != submission.getDispatchVersion()
                || submission.getStatus() != SubmissionStatus.QUEUED) {
            return Optional.empty();
        }

        long previousAttempts = attemptRepository.countBySubmissionId(submission.getId());
        if (previousAttempts >= maxAttempts) {
            submission.failInternally();
            return Optional.empty();
        }
        Instant now = clock.instant();
        int attemptNumber = Math.toIntExact(previousAttempts + 1);
        JudgingAttempt attempt = new JudgingAttempt(
                UUID.randomUUID(),
                submission.getId(),
                attemptNumber,
                now);
        submission.beginAttempt(job.dispatchVersion(), now.plusMillis(leaseMillis));
        attemptRepository.save(attempt);

        Problem problem = problemRepository.findById(submission.getProblemId())
                .orElseThrow(() -> new IllegalStateException("Submission references a missing problem"));
        List<JudgingTestCase> testCases = testCaseRepository
                .findByProblemIdOrderByPositionAsc(problem.getId())
                .stream()
                .map(JudgingStateService::toTestCase)
                .toList();
        if (testCases.isEmpty()) {
            attempt.fail(now);
            submission.failInternally();
            return Optional.empty();
        }
        return Optional.of(new JudgingWorkItem(
                submission.getId(),
                job.dispatchVersion(),
                attempt.getId(),
                attemptNumber,
                submission.getSourceCode(),
                problem.getTimeLimitMillis(),
                problem.getMemoryLimitBytes(),
                testCases));
    }

    @Transactional
    public boolean beginJudging(UUID submissionId, int dispatchVersion) {
        Optional<Submission> candidate = submissionRepository.findByIdForUpdate(submissionId);
        if (candidate.isEmpty()) {
            return false;
        }
        Submission submission = candidate.get();
        if (submission.getDispatchVersion() != dispatchVersion
                || submission.getStatus() != SubmissionStatus.COMPILING) {
            return false;
        }
        submission.beginJudging();
        submission.renewLease(clock.instant().plusMillis(leaseMillis));
        return true;
    }

    @Transactional
    public boolean renewLease(UUID submissionId, int dispatchVersion) {
        Optional<Submission> candidate = submissionRepository.findByIdForUpdate(submissionId);
        if (candidate.isEmpty()) {
            return false;
        }
        Submission submission = candidate.get();
        if (submission.getDispatchVersion() != dispatchVersion
                || submission.getStatus() != SubmissionStatus.JUDGING) {
            return false;
        }
        submission.renewLease(clock.instant().plusMillis(leaseMillis));
        return true;
    }

    @Transactional
    public void complete(
            JudgingWorkItem workItem,
            SubmissionVerdict verdict,
            List<TestCaseResult> results,
            Long executionTimeMillis,
            Long memoryUsedBytes) {
        Optional<Submission> candidate = submissionRepository.findByIdForUpdate(workItem.submissionId());
        if (candidate.isEmpty()) {
            return;
        }
        Submission submission = candidate.get();
        if (submission.getDispatchVersion() != workItem.dispatchVersion()
                || (submission.getStatus() != SubmissionStatus.COMPILING
                && submission.getStatus() != SubmissionStatus.JUDGING)) {
            return;
        }
        JudgingAttempt attempt = attemptRepository.findById(workItem.attemptId())
                .orElseThrow(() -> new IllegalStateException("Judging attempt was not found"));
        if (attempt.isRunning()) {
            attempt.complete(clock.instant());
        }
        testCaseResultRepository.saveAll(results);
        if (verdict == SubmissionVerdict.INTERNAL_ERROR) {
            submission.failInternally();
        } else {
            submission.complete(verdict, executionTimeMillis, memoryUsedBytes);
        }
    }

    @Transactional
    public void retryOrFail(JudgingWorkItem workItem) {
        Optional<Submission> candidate = submissionRepository.findByIdForUpdate(workItem.submissionId());
        if (candidate.isEmpty()) {
            return;
        }
        Submission submission = candidate.get();
        if (submission.getDispatchVersion() != workItem.dispatchVersion()
                || (submission.getStatus() != SubmissionStatus.COMPILING
                && submission.getStatus() != SubmissionStatus.JUDGING)) {
            return;
        }
        attemptRepository.findById(workItem.attemptId())
                .orElseThrow(() -> new IllegalStateException("Judging attempt was not found"))
                .fail(clock.instant());
        if (workItem.attemptNumber() >= maxAttempts) {
            submission.failInternally();
            return;
        }
        submission.requeue();
        outboxRepository.save(new JudgingOutboxEvent(
                submission.getId(), submission.getDispatchVersion(), clock.instant()));
    }

    @Transactional
    public void recoverExpiredAttempts() {
        Instant now = clock.instant();
        List<Submission> stale = submissionRepository
                .findTop100ByStatusInAndLeaseExpiresAtBeforeOrderByLeaseExpiresAtAsc(
                        List.of(SubmissionStatus.COMPILING, SubmissionStatus.JUDGING), now);
        for (Submission selected : stale) {
            Optional<Submission> candidate = submissionRepository.findByIdForUpdate(selected.getId());
            if (candidate.isEmpty()) {
                continue;
            }
            Submission submission = candidate.get();
            if (submission.getLeaseExpiresAt() == null || submission.getLeaseExpiresAt().isAfter(now)
                    || (submission.getStatus() != SubmissionStatus.COMPILING
                    && submission.getStatus() != SubmissionStatus.JUDGING)) {
                continue;
            }
            attemptRepository.findBySubmissionIdOrderByAttemptNumberAsc(submission.getId()).stream()
                    .filter(JudgingAttempt::isRunning)
                    .reduce((first, second) -> second)
                    .ifPresent(attempt -> attempt.fail(now));
            long attempts = attemptRepository.countBySubmissionId(submission.getId());
            if (attempts >= maxAttempts) {
                submission.failInternally();
            } else {
                submission.requeue();
                outboxRepository.save(new JudgingOutboxEvent(
                        submission.getId(), submission.getDispatchVersion(), now));
            }
        }
    }

    private static JudgingTestCase toTestCase(ProblemTestCase testCase) {
        return new JudgingTestCase(testCase.getId(), testCase.getInput(), testCase.getExpectedOutput());
    }
}
