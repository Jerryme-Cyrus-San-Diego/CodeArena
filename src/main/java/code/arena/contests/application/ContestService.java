package code.arena.contests.application;

import code.arena.contests.api.dto.ContestResponse;
import code.arena.contests.api.dto.CreateContestRequest;

import java.util.List;
import java.util.UUID;

public interface ContestService {

    List<ContestResponse> browsePublished();

    ContestResponse getContest(UUID contestId);

    ContestResponse createContest(UUID administratorAccountId, CreateContestRequest request);
}
