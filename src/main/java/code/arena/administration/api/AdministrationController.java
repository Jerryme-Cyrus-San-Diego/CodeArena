package code.arena.administration.api;

import code.arena.administration.api.dto.ModerationActionRequest;
import code.arena.administration.api.dto.ModerationActionResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/admin/moderation")
public interface AdministrationController {

    @PostMapping("/actions")
    ModerationActionResponse recordModerationAction(@RequestBody ModerationActionRequest request);
}
