package code.arena.administration.domain;

import java.time.Instant;
import java.util.UUID;

public class ContentReport {
    private UUID id;
    private UUID reporterAccountId;
    private String targetType;
    private UUID targetId;
    private String reason;
    private String status;
    private Instant createdAt;

    public ContentReport() {
    }

    public ContentReport(UUID id, UUID reporterAccountId, String targetType, UUID targetId,
                        String reason, String status, Instant createdAt) {
        this.id = id;
        this.reporterAccountId = reporterAccountId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getReporterAccountId() {
        return reporterAccountId;
    }

    public void setReporterAccountId(UUID reporterAccountId) {
        this.reporterAccountId = reporterAccountId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public UUID getTargetId() {
        return targetId;
    }

    public void setTargetId(UUID targetId) {
        this.targetId = targetId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
