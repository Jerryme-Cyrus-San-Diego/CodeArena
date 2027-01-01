package code.arena.community.application;

import code.arena.community.api.dto.CommentResponse;
import code.arena.community.api.dto.CreateCommentRequest;
import code.arena.community.api.dto.CreateSharedSolutionRequest;
import code.arena.community.api.dto.SharedSolutionResponse;

import java.util.List;
import java.util.UUID;

public interface CommunityService {

    List<CommentResponse> getComments(UUID problemId);

    CommentResponse addComment(UUID accountId, UUID problemId, CreateCommentRequest request);

    List<SharedSolutionResponse> getSolutions(UUID accountId, UUID problemId);

    SharedSolutionResponse shareSolution(

            UUID accountId, UUID problemId, CreateSharedSolutionRequest request);
}
