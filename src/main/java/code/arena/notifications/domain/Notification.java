package code.arena.notifications.domain;

import java.time.Instant;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRecipientAccountId() {
        return recipientAccountId;
    }

    public void setRecipientAccountId(UUID recipientAccountId) {
        this.recipientAccountId = recipientAccountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }
}
