package code.arena.participation.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

}
