package code.arena.administration.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModerationAction {
    private UUID id;
    private UUID administratorAccountId;
    private UUID targetAccountId;
    private String actionType;
    private String reason;
    private Instant createdAt;

    public ModerationAction() {
    }

    public ModerationAction(UUID id, UUID administratorAccountId, UUID targetAccountId,
                           String actionType, String reason, Instant createdAt) {
        this.id = id;
        this.administratorAccountId = administratorAccountId;
        this.targetAccountId = targetAccountId;
        this.actionType = actionType;
        this.reason = reason;
        this.createdAt = createdAt;
    }

}
