package code.arena.problems.api.dto;

import java.util.List;

public record ProblemBrowseResponse(
        List<ProblemResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
