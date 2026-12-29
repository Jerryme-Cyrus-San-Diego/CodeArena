package code.arena.participation.api.dto;

import java.time.Instant;
import java.util.UUID;

public record ContestRegistrationResponse(UUID contestId, Instant registeredAt) {
}
