package code.arena.users.api;

import code.arena.users.api.dto.UpdateUserProfileRequest;
import code.arena.users.api.dto.UserProfileResponse;
import code.arena.auth.security.AccountPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/users")
public interface UserProfileController {

    @GetMapping("/me/profile")
    UserProfileResponse getOwnProfile(@AuthenticationPrincipal AccountPrincipal principal);

    @PutMapping("/me/profile")
    UserProfileResponse updateOwnProfile(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody UpdateUserProfileRequest request);

    @GetMapping("/{accountId}/profile")
    UserProfileResponse getPublicProfile(@PathVariable UUID accountId);

    @GetMapping("/profile-images")
    List<String> getProfileImageKeys();
}
