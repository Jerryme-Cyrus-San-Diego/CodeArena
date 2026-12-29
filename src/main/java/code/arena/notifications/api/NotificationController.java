package code.arena.notifications.api;

import code.arena.notifications.api.dto.NotificationResponse;
import code.arena.auth.security.AccountPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping("/api/v1/notifications")
public interface NotificationController {

    @GetMapping
    List<NotificationResponse> getNotifications(@AuthenticationPrincipal AccountPrincipal principal);
}
