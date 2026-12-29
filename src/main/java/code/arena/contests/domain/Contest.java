package code.arena.contests.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Contest {
    private UUID id;
    private String name;
    private String description;
    private Instant startsAt;
    private Instant endsAt;
    private ContestState state;

    public Contest() {
    }

    public Contest(UUID id, String name, String description, Instant startsAt, Instant endsAt, ContestState state) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.state = state;
    }

}
