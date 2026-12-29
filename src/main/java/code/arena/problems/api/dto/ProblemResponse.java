package code.arena.problems.api.dto;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public record ProblemResponse(
        UUID id,
        String title,
        String description,
        String inputFormat,
        String outputFormat,
        String constraints,
        String difficulty,
        String supportedLanguage,
        Duration timeLimit,
        long memoryLimitBytes,
        List<ProblemSampleResponse> samples) {
}
