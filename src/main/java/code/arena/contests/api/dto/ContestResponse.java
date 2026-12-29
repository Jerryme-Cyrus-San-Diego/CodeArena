package code.arena.contests.api.dto;

import code.arena.contests.domain.ContestState;

import java.time.Instant;
import java.util.UUID;

public record ContestResponse(
        UUID id,
        String name,
        String description,
        Instant startsAt,
        Instant endsAt,
        ContestState state) {
}
