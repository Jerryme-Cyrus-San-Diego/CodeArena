package code.arena.problems.domain;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProblemSample {
    private UUID id;
    private String input;
    private String expectedOutput;

    public ProblemSample() {
    }

    public ProblemSample(UUID id, String input, String expectedOutput) {
        this.id = id;
        this.input = input;
        this.expectedOutput = expectedOutput;
    }

}
