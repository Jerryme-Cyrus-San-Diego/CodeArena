package code.arena.leaderboard.api;

import code.arena.leaderboard.api.dto.LeaderboardStandingResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/contests/{contestId}/leaderboard")
public interface LeaderboardController {

    @GetMapping
    List<LeaderboardStandingResponse> getStandings(@PathVariable UUID contestId);
}
