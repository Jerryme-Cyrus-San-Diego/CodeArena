package code.arena.administration.api;

import code.arena.administration.api.dto.ModerationActionRequest;
import code.arena.administration.api.dto.ModerationActionResponse;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/admin/moderation")
public interface AdministrationController {

    @PostMapping("/actions")
    @PreAuthorize("hasAuthority('MODERATION')")
    ModerationActionResponse recordModerationAction(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody ModerationActionRequest request);
}
