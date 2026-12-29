package code.arena.leaderboard.application;

import code.arena.leaderboard.api.dto.LeaderboardStandingResponse;

import java.util.List;
import java.util.UUID;

public interface LeaderboardService {

    List<LeaderboardStandingResponse> getStandings(UUID contestId);
}
