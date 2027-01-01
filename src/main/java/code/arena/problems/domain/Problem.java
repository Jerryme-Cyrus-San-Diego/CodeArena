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
@Table(name = "arena_problem")
@Getter
public class Problem {

    @Id
    private UUID id;

    @Column(name = "author_account_id", nullable = false)
    private UUID authorAccountId;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "input_format", nullable = false, columnDefinition = "TEXT")
    private String inputFormat;

    @Column(name = "output_format", nullable = false, columnDefinition = "TEXT")
    private String outputFormat;

    @Column(name = "problem_constraints", nullable = false, columnDefinition = "TEXT")
    private String constraints;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ProblemDifficulty difficulty;

    @Column(name = "supported_language", nullable = false, length = 24)
    private String supportedLanguage;

    @Column(name = "time_limit_millis", nullable = false)
    private long timeLimitMillis;

    @Column(name = "memory_limit_bytes", nullable = false)
    private long memoryLimitBytes;

    @Enumerated(EnumType.STRING)
    @Column(name = "publication_status", nullable = false, length = 24)
    private ProblemPublicationStatus publicationStatus;

    protected Problem() {
    }

    public Problem(
            UUID id,
            UUID authorAccountId,
            String title,
            String description,
            String inputFormat,
            String outputFormat,
            String constraints,
            ProblemDifficulty difficulty,
            long timeLimitMillis,
            long memoryLimitBytes) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.title = title;
        this.description = description;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.constraints = constraints;
        this.difficulty = difficulty;
        this.supportedLanguage = "JAVA";
        this.timeLimitMillis = timeLimitMillis;
        this.memoryLimitBytes = memoryLimitBytes;
        this.publicationStatus = ProblemPublicationStatus.DRAFT;
    }

    public boolean isEditableByAuthor() {
        return publicationStatus == ProblemPublicationStatus.DRAFT
                || publicationStatus == ProblemPublicationStatus.REJECTED;
    }

    public void updateContent(
            String title,
            String description,
            String inputFormat,
            String outputFormat,
            String constraints,
            ProblemDifficulty difficulty,
            long timeLimitMillis,
            long memoryLimitBytes) {
        this.title = title;
        this.description = description;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.constraints = constraints;
        this.difficulty = difficulty;
        this.timeLimitMillis = timeLimitMillis;
        this.memoryLimitBytes = memoryLimitBytes;
    }

    public void submitForReview() {
        this.publicationStatus = ProblemPublicationStatus.PENDING_REVIEW;
    }

    public void applyReview(ProblemReviewDecision decision) {
        this.publicationStatus = decision == ProblemReviewDecision.APPROVE
                ? ProblemPublicationStatus.PUBLISHED
                : ProblemPublicationStatus.REJECTED;
    }

    public void archive() {
        this.publicationStatus = ProblemPublicationStatus.ARCHIVED;
    }
}
