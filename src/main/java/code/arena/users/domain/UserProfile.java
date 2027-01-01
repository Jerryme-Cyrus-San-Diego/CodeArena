package code.arena.users.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "arena_user_profile")
@Getter
public class UserProfile {

    @Id
    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "display_name", nullable = false, length = 50)
    private String displayName;

    @Column(nullable = false, length = 500)
    private String bio;

    @Column(name = "predefined_image_key", nullable = false, length = 24)
    private String predefinedImageKey;

    protected UserProfile() {
    }

    public UserProfile(UUID accountId, String displayName, String bio, String predefinedImageKey) {
        this.accountId = accountId;
        this.displayName = displayName;
        this.bio = bio;
        this.predefinedImageKey = predefinedImageKey;
    }

    public void update(String displayName, String bio, String predefinedImageKey) {
        this.displayName = displayName;
        this.bio = bio;
        this.predefinedImageKey = predefinedImageKey;
    }
}
