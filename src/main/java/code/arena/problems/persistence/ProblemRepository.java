package code.arena.problems.persistence;

import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemDifficulty;
import code.arena.problems.domain.ProblemPublicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface ProblemRepository extends JpaRepository<Problem, UUID> {

    Page<Problem> findByPublicationStatusOrderByTitleAscIdAsc(
            ProblemPublicationStatus status, Pageable pageable);

    Page<Problem> findByPublicationStatusAndDifficultyOrderByTitleAscIdAsc(
            ProblemPublicationStatus status, ProblemDifficulty difficulty, Pageable pageable);

    Optional<Problem> findByIdAndAuthorAccountId(UUID problemId, UUID authorAccountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select problem from Problem problem where problem.id = :problemId")
    Optional<Problem> findByIdForUpdate(@Param("problemId") UUID problemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select problem from Problem problem
            where problem.id = :problemId and problem.authorAccountId = :authorAccountId
            """)
    Optional<Problem> findOwnedByIdForUpdate(
            @Param("problemId") UUID problemId,
            @Param("authorAccountId") UUID authorAccountId);
}
