package code.arena.notifications.persistence;

import code.arena.notifications.domain.Notification;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository {

    List<Notification> findByRecipientAccountId(UUID accountId);

    Notification save(Notification notification);
}
