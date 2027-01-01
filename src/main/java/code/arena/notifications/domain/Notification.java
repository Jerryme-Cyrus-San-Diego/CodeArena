package code.arena.notifications.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Notification {
    private UUID id;
    private UUID recipientAccountId;
    private String type;
    private String message;
    private Instant createdAt;
    private Instant readAt;

    public Notification() {
    }

    public Notification(UUID id, UUID recipientAccountId, String type, String message,
                       Instant createdAt, Instant readAt) {
        this.id = id;
        this.recipientAccountId = recipientAccountId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.readAt = readAt;
    }

}
