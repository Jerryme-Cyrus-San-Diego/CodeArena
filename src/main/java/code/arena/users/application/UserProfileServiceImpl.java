package code.arena.users.application;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.shared.exception.CodeArenaBaseException;
import code.arena.users.api.dto.UpdateUserProfileRequest;
import code.arena.users.api.dto.UserProfileResponse;
import code.arena.users.domain.ProfileImageKey;
import code.arena.users.domain.UserProfile;
import code.arena.users.persistence.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository profileRepository;
    private final AccountRepository accountRepository;

    public UserProfileServiceImpl(
            UserProfileRepository profileRepository,
            AccountRepository accountRepository) {
        this.profileRepository = profileRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public UserProfileResponse getProfile(UUID accountId) {
        return toResponse(getOrCreateProfile(accountId));
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(UUID accountId, UpdateUserProfileRequest request) {
        UserProfile profile = getOrCreateProfile(accountId);
        profile.update(
                request.displayName().trim(),
                request.bio().trim(),
                request.predefinedImageKey());
        return toResponse(profileRepository.save(profile));
    }

    @Override
    public List<String> getProfileImageKeys() {
        return ProfileImageKey.keys();
    }

    private UserProfile getOrCreateProfile(UUID accountId) {
        return profileRepository.findByAccountId(accountId).orElseGet(() -> createProfile(accountId));
    }

    private UserProfile createProfile(UUID accountId) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ProfileAccountNotFoundException(accountId));

        return profileRepository.findByAccountId(accountId).orElseGet(() ->
                profileRepository.saveAndFlush(new UserProfile(
                        accountId,
                        account.getUsername(),
                        "",
                        ProfileImageKey.DEFAULT.key())));
    }

    private static UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getDisplayName(),
                profile.getBio(),
                profile.getPredefinedImageKey());
    }

    public static class ProfileAccountNotFoundException extends CodeArenaBaseException {
        public ProfileAccountNotFoundException(UUID accountId) {
            super("Account does not exist: " + accountId, HttpStatus.NOT_FOUND);
        }
    }
}
