package code.arena.contests.persistence;

import code.arena.contests.domain.ContestProblem;

import java.util.List;
import java.util.UUID;

public interface ContestProblemRepository {

    List<ContestProblem> findByContestId(UUID contestId);

    ContestProblem save(ContestProblem contestProblem);
}
