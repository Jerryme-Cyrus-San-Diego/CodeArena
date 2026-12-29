package code.arena.administration.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

}
