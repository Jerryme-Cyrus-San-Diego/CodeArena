package code.arena.leaderboard.api.dto;

import java.util.UUID;

public record LeaderboardStandingResponse(
        UUID accountId,
        int rank,
        int solvedProblemCount,
        long penaltyTime) {
}
