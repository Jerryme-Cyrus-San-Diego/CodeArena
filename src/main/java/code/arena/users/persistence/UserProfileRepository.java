package code.arena.users.persistence;

import code.arena.users.domain.UserProfile;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileRepository {

    Optional<UserProfile> findByAccountId(UUID accountId);

    UserProfile save(UserProfile profile);
}
