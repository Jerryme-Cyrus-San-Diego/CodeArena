package code.arena.problems.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "arena_problem_test_case")
@Getter
public class ProblemTestCase {

    @Id
    private UUID id;

    @Column(name = "problem_id", nullable = false)
    private UUID problemId;

    @Column(name = "sort_order", nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TestCaseVisibility visibility;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String input;

    @Column(name = "expected_output", nullable = false, columnDefinition = "TEXT")
    private String expectedOutput;

    protected ProblemTestCase() {
    }

    public ProblemTestCase(
            UUID id,
            UUID problemId,
            int position,
            TestCaseVisibility visibility,
            String input,
            String expectedOutput) {
        this.id = id;
        this.problemId = problemId;
        this.position = position;
        this.visibility = visibility;
        this.input = input;
        this.expectedOutput = expectedOutput;
    }
}
