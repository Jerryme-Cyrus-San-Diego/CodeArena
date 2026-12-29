package code.arena.users.api;

import code.arena.users.api.dto.UpdateUserProfileRequest;
import code.arena.users.api.dto.UserProfileResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/users")
public interface UserProfileController {

    @GetMapping("/me/profile")
    UserProfileResponse getProfile();

    @PutMapping("/me/profile")
    UserProfileResponse updateProfile(@RequestBody UpdateUserProfileRequest request);
}
