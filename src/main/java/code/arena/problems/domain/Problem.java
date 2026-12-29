package code.arena.problems.domain;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAuthorAccountId() {
        return authorAccountId;
    }

    public void setAuthorAccountId(UUID authorAccountId) {
        this.authorAccountId = authorAccountId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInputFormat() {
        return inputFormat;
    }

    public void setInputFormat(String inputFormat) {
        this.inputFormat = inputFormat;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }

    public String getConstraints() {
        return constraints;
    }

    public void setConstraints(String constraints) {
        this.constraints = constraints;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getSupportedLanguage() {
        return supportedLanguage;
    }

    public void setSupportedLanguage(String supportedLanguage) {
        this.supportedLanguage = supportedLanguage;
    }

    public Duration getTimeLimit() {
        return timeLimit;
    }

    public void setTimeLimit(Duration timeLimit) {
        this.timeLimit = timeLimit;
    }

    public long getMemoryLimitBytes() {
        return memoryLimitBytes;
    }

    public void setMemoryLimitBytes(long memoryLimitBytes) {
        this.memoryLimitBytes = memoryLimitBytes;
    }

    public List<ProblemSample> getSamples() {
        return samples;
    }

    public void setSamples(List<ProblemSample> samples) {
        this.samples = samples;
    }

    public ProblemPublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public void setPublicationStatus(ProblemPublicationStatus publicationStatus) {
        this.publicationStatus = publicationStatus;
    }
}
