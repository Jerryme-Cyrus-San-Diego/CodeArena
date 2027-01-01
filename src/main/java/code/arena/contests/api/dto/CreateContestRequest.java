package code.arena.contests.api.dto;

import java.time.Instant;

public record CreateContestRequest(
        String name,
        String description,
        Instant startsAt,
        Instant endsAt) {
}
