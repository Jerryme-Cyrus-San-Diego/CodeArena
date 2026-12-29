package code.arena.notifications.application;

import code.arena.notifications.api.dto.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    List<NotificationResponse> getNotifications(UUID recipientAccountId);
}
