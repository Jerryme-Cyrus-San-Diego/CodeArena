package code.arena.submissions.domain;

import java.time.Instant;
import java.util.UUID;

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

    public UUID getProblemId() {
        return problemId;
    }

    public void setProblemId(UUID problemId) {
        this.problemId = problemId;
    }

    public UUID getContestId() {
        return contestId;
    }

    public void setContestId(UUID contestId) {
        this.contestId = contestId;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public SubmissionVerdict getVerdict() {
        return verdict;
    }

    public void setVerdict(SubmissionVerdict verdict) {
        this.verdict = verdict;
    }
}
