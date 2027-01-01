package code.arena.judging.application;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.domain.TestCaseResult;
import code.arena.judging.domain.TestCaseVerdict;
import code.arena.submissions.domain.SubmissionVerdict;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Profile("judging-worker")
public class JudgingServiceImpl implements JudgingService {
    private final JudgingStateService stateService;
    private final JavaSandbox sandbox;
    private final Clock clock;

    public JudgingServiceImpl(JudgingStateService stateService, JavaSandbox sandbox, Clock clock) {
        this.stateService = stateService;
        this.sandbox = sandbox;
        this.clock = clock;
    }

    @Override
    public void handleJob(JudgingJob job) {
        Optional<JudgingWorkItem> claimed = stateService.claim(job);
        if (claimed.isEmpty()) {
            return;
        }
        JudgingWorkItem workItem = claimed.get();
        CompiledJavaProgram program = null;
        try {
            program = sandbox.compile(
                    workItem.submissionId(),
                    workItem.attemptId(),
                    workItem.sourceCode(),
                    workItem.memoryLimitBytes());
            if (!stateService.beginJudging(workItem.submissionId(), workItem.dispatchVersion())) {
                return;
            }

            List<TestCaseResult> results = new ArrayList<>();
            long totalExecutionMillis = 0;
            SubmissionVerdict finalVerdict = SubmissionVerdict.ACCEPTED;
            for (JudgingTestCase testCase : workItem.testCases()) {
                if (!stateService.renewLease(workItem.submissionId(), workItem.dispatchVersion())) {
                    return;
                }
                SandboxExecutionResult result = sandbox.execute(
                        program,
                        testCase.id(),
                        testCase.input(),
                        testCase.expectedOutput(),
                        workItem.timeLimitMillis(),
                        workItem.memoryLimitBytes());
                totalExecutionMillis = Math.addExact(totalExecutionMillis, result.executionTimeMillis());
                results.add(new TestCaseResult(
                        UUID.randomUUID(),
                        workItem.attemptId(),
                        testCase.id(),
                        result.verdict(),
                        result.executionTimeMillis(),
                        result.memoryUsedBytes(),
                        clock.instant()));
                if (result.verdict() != TestCaseVerdict.ACCEPTED) {
                    finalVerdict = toSubmissionVerdict(result.verdict());
                    break;
                }
            }
            stateService.complete(
                    workItem,
                    finalVerdict,
                    results,
                    totalExecutionMillis,
                    null);
        } catch (CompilationFailureException exception) {
            stateService.complete(
                    workItem,
                    SubmissionVerdict.COMPILATION_ERROR,
                    List.of(),
                    0L,
                    null);
        } catch (SandboxInfrastructureException exception) {
            stateService.retryOrFail(workItem);
        } finally {
            if (program != null) {
                sandbox.cleanup(program);
            }
        }
    }

    @Override
    @Scheduled(fixedDelayString = "${codearena.judging.recovery-interval-ms:30000}")
    public void recoverExpiredAttempts() {
        stateService.recoverExpiredAttempts();
    }

    private static SubmissionVerdict toSubmissionVerdict(TestCaseVerdict verdict) {
        return switch (verdict) {
            case ACCEPTED -> SubmissionVerdict.ACCEPTED;
            case WRONG_ANSWER -> SubmissionVerdict.WRONG_ANSWER;
            case TIME_LIMIT_EXCEEDED -> SubmissionVerdict.TIME_LIMIT_EXCEEDED;
            case MEMORY_LIMIT_EXCEEDED -> SubmissionVerdict.MEMORY_LIMIT_EXCEEDED;
            case RUNTIME_ERROR -> SubmissionVerdict.RUNTIME_ERROR;
        };
    }
}
