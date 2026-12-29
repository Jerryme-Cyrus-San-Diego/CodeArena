package code.arena.problems.domain;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Problem {
    private UUID id;
    private UUID authorAccountId;
    private String title;
    private String description;
    private String inputFormat;
    private String outputFormat;
    private String constraints;
    private String difficulty;
    private String supportedLanguage;
    private Duration timeLimit;
    private long memoryLimitBytes;
    private List<ProblemSample> samples;
    private ProblemPublicationStatus publicationStatus;

    public Problem() {
    }

    public Problem(UUID id, UUID authorAccountId, String title, String description, String inputFormat,
                   String outputFormat, String constraints, String difficulty, String supportedLanguage,
                   Duration timeLimit, long memoryLimitBytes, List<ProblemSample> samples,
                   ProblemPublicationStatus publicationStatus) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.title = title;
        this.description = description;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.constraints = constraints;
        this.difficulty = difficulty;
        this.supportedLanguage = supportedLanguage;
        this.timeLimit = timeLimit;
        this.memoryLimitBytes = memoryLimitBytes;
        this.samples = samples;
        this.publicationStatus = publicationStatus;
    }

}
