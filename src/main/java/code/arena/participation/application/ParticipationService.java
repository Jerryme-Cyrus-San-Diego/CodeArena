package code.arena.participation.application;

import code.arena.participation.api.dto.ContestRegistrationResponse;

import java.util.UUID;

public interface ParticipationService {

    ContestRegistrationResponse register(UUID accountId, UUID contestId);
}
