package code.arena.problems.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "arena_problem_hint")
@Getter
public class Hint {

    @Id
    private UUID id;

    @Column(name = "problem_id", nullable = false)
    private UUID problemId;

    @Column(name = "sort_order", nullable = false)
    private int position;

    @Column(nullable = false, length = 2000)
    private String content;

    protected Hint() {
    }

    public Hint(UUID id, UUID problemId, int position, String content) {
        this.id = id;
        this.problemId = problemId;
        this.position = position;
        this.content = content;
    }
}
