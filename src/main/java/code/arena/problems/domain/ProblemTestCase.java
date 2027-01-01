package code.arena.problems.domain;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProblemTestCase {
    private UUID id;
    private UUID problemId;
    private String input;
    private String expectedOutput;
    private boolean hidden;

    public ProblemTestCase() {
    }

    public ProblemTestCase(UUID id, UUID problemId, String input, String expectedOutput, boolean hidden) {
        this.id = id;
        this.problemId = problemId;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.hidden = hidden;
    }

}
