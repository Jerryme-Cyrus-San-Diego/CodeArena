package code.arena.participation.domain;

import java.time.Instant;
import java.util.UUID;

public class ContestRegistration {
    private UUID id;
    private UUID accountId;
    private UUID contestId;
    private Instant registeredAt;

    public ContestRegistration() {
    }

    public ContestRegistration(UUID id, UUID accountId, UUID contestId, Instant registeredAt) {
        this.id = id;
        this.accountId = accountId;
        this.contestId = contestId;
        this.registeredAt = registeredAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public UUID getContestId() {
        return contestId;
    }

    public void setContestId(UUID contestId) {
        this.contestId = contestId;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Instant registeredAt) {
        this.registeredAt = registeredAt;
    }
}
