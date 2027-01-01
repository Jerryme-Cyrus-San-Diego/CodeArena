package code.arena.problems.api.dto;

import code.arena.problems.domain.ProblemDifficulty;

import java.util.List;
import java.util.UUID;

public record ProblemResponse(
        UUID id,
        UUID authorAccountId,
        String title,
        String description,
        String inputFormat,
        String outputFormat,
        String constraints,
        ProblemDifficulty difficulty,
        String supportedLanguage,
        long timeLimitMillis,
        long memoryLimitBytes,
        List<ProblemTestCaseResponse> samples,
        List<String> hints) {
}
