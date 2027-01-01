package code.arena.submissions.api.dto;

import java.util.List;

public record SubmissionHistoryResponse(
        List<SubmissionResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
