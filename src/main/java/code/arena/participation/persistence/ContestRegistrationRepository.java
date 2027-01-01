package code.arena.participation.persistence;

import code.arena.participation.domain.ContestRegistration;

import java.util.Optional;
import java.util.UUID;

public interface ContestRegistrationRepository {

    Optional<ContestRegistration> findByAccountIdAndContestId(UUID accountId, UUID contestId);

    ContestRegistration save(ContestRegistration registration);
}
