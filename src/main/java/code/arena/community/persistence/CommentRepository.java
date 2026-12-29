package code.arena.community.persistence;

import code.arena.community.domain.Comment;

import java.util.List;
import java.util.UUID;

public interface CommentRepository {

    List<Comment> findByProblemId(UUID problemId);

    Comment save(Comment comment);
}
