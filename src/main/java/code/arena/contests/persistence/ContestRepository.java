package code.arena.contests.persistence;

import code.arena.contests.domain.Contest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContestRepository {

    Optional<Contest> findById(UUID contestId);

    List<Contest> findPublished();

    Contest save(Contest contest);
}
