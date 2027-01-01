package code.arena.users.application;

import code.arena.users.api.dto.UpdateUserProfileRequest;
import code.arena.users.api.dto.UserProfileResponse;

import java.util.List;
import java.util.UUID;

public interface UserProfileService {

    UserProfileResponse getProfile(UUID accountId);

    UserProfileResponse updateProfile(UUID accountId, UpdateUserProfileRequest request);

    List<String> getProfileImageKeys();
}
