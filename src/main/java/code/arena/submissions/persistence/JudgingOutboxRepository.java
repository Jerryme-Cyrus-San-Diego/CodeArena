package code.arena.submissions.persistence;

import code.arena.submissions.domain.JudgingOutboxEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JudgingOutboxRepository extends JpaRepository<JudgingOutboxEvent, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select event from JudgingOutboxEvent event where event.publishedAt is null order by event.createdAt")
    List<JudgingOutboxEvent> lockPending(Pageable pageable);
}
