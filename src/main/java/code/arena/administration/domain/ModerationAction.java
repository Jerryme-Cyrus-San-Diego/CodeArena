package code.arena.administration.domain;

import java.time.Instant;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAdministratorAccountId() {
        return administratorAccountId;
    }

    public void setAdministratorAccountId(UUID administratorAccountId) {
        this.administratorAccountId = administratorAccountId;
    }

    public UUID getTargetAccountId() {
        return targetAccountId;
    }

    public void setTargetAccountId(UUID targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
