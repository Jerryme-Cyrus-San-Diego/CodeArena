package code.arena.problems.api.dto;

import code.arena.problems.domain.ProblemDifficulty;
import code.arena.problems.domain.ProblemPublicationStatus;

import java.util.List;
import java.util.UUID;

public record ProblemAuthorResponse(
        UUID id,
        UUID authorAccountId,
        ProblemPublicationStatus publicationStatus,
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
        List<ProblemTestCaseResponse> hiddenTestCases,
        List<String> hints,
        List<ProblemReviewResponse> reviews) {
}
