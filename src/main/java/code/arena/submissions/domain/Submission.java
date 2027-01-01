package code.arena.submissions.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Submission {
    private UUID id;
    private UUID authorAccountId;
    private UUID problemId;
    private UUID contestId;
    private String sourceCode;
    private String language;
    private Instant submittedAt;
    private SubmissionStatus status;
    private SubmissionVerdict verdict;

    public Submission() {
    }

    public Submission(UUID id, UUID authorAccountId, UUID problemId, UUID contestId, String sourceCode,
                     String language, Instant submittedAt, SubmissionStatus status, SubmissionVerdict verdict) {
        this.id = id;
        this.authorAccountId = authorAccountId;
        this.problemId = problemId;
        this.contestId = contestId;
        this.sourceCode = sourceCode;
        this.language = language;
        this.submittedAt = submittedAt;
        this.status = status;
        this.verdict = verdict;
    }

}
