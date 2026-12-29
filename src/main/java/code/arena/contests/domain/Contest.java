package code.arena.contests.domain;

import java.time.Instant;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = endsAt;
    }

    public ContestState getState() {
        return state;
    }

    public void setState(ContestState state) {
        this.state = state;
    }
}
