package code.arena.users.api;

import code.arena.auth.security.AccountPrincipal;
import code.arena.users.api.dto.UpdateUserProfileRequest;
import code.arena.users.api.dto.UserProfileResponse;
import code.arena.users.application.UserProfileService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class UserProfileRestController implements UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileRestController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @Override
    public UserProfileResponse getOwnProfile(AccountPrincipal principal) {
        return userProfileService.getProfile(principal.getAccountId());
    }

    @Override
    public UserProfileResponse updateOwnProfile(
            AccountPrincipal principal, UpdateUserProfileRequest request) {
        return userProfileService.updateProfile(principal.getAccountId(), request);
    }

    @Override
    public UserProfileResponse getPublicProfile(UUID accountId) {
        return userProfileService.getProfile(accountId);
    }

    @Override
    public List<String> getProfileImageKeys() {
        return userProfileService.getProfileImageKeys();
    }
}
