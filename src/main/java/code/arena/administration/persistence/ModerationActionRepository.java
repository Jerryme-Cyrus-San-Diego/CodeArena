package code.arena.administration.persistence;

import code.arena.administration.domain.ModerationAction;

import java.util.List;
import java.util.UUID;

public interface ModerationActionRepository {

    List<ModerationAction> findByTargetAccountId(UUID accountId);

    ModerationAction save(ModerationAction action);
}
