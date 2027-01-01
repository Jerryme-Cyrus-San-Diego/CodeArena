package code.arena.users;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.users.domain.UserProfile;
import code.arena.users.persistence.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserProfileApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void clearDatabase() {
        jdbcTemplate.update("DELETE FROM arena_test_case_result");
        jdbcTemplate.update("DELETE FROM arena_judging_attempt");
        jdbcTemplate.update("DELETE FROM arena_judging_outbox");
        jdbcTemplate.update("DELETE FROM arena_submission");
        jdbcTemplate.update("DELETE FROM arena_problem_review");
        jdbcTemplate.update("DELETE FROM arena_problem_hint");
        jdbcTemplate.update("DELETE FROM arena_problem_test_case");
        jdbcTemplate.update("DELETE FROM arena_problem");
        jdbcTemplate.update("DELETE FROM arena_user_profile");
        jdbcTemplate.update("DELETE FROM arena_audit_record");
        jdbcTemplate.update("DELETE FROM arena_admin_permission");
        jdbcTemplate.update("DELETE FROM password_reset_token");
        accountRepository.deleteAll();
    }

    @Test
    void lazilyCreatesOwnProfileAndReturnsOnlyPublicProfileFields() throws Exception {
        MockHttpSession session = registerAndLogin("alice", "alice@example.com");
        Account account = accountRepository.findByUsernameIgnoreCase("alice").orElseThrow();

        assertEquals(0, profileRepository.count());
        mockMvc.perform(get("/api/v1/users/me/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("alice"))
                .andExpect(jsonPath("$.bio").value(""))
                .andExpect(jsonPath("$.predefinedImageKey").value("default"))
                .andExpect(jsonPath("$.accountId").doesNotExist())
                .andExpect(jsonPath("$.username").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        assertEquals(1, profileRepository.count());
        assertEquals(account.getId(), profileRepository.findByAccountId(account.getId())
                .orElseThrow().getAccountId());
    }

    @Test
    void authenticatedUsersCanReadAnotherProfileButCanOnlyUpdateTheirOwn() throws Exception {
        MockHttpSession aliceSession = registerAndLogin("alice", "alice@example.com");
        Account alice = accountRepository.findByUsernameIgnoreCase("alice").orElseThrow();
        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(aliceSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Alice A.", "Problem solver", "algorithm")))
                .andExpect(status().isOk());

        MockHttpSession bobSession = registerAndLogin("bob", "bob@example.com");
        mockMvc.perform(get("/api/v1/users/" + alice.getId() + "/profile")
                        .session(bobSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Alice A."))
                .andExpect(jsonPath("$.bio").value("Problem solver"))
                .andExpect(jsonPath("$.predefinedImageKey").value("algorithm"))
                .andExpect(jsonPath("$.email").doesNotExist());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(bobSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Bob B.", "Contest fan", "brackets")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/" + alice.getId() + "/profile")
                        .session(bobSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Alice A."))
                .andExpect(jsonPath("$.bio").value("Problem solver"));
        assertEquals(2, profileRepository.count());
    }

    @Test
    void rejectsInvalidProfileFieldsWithoutChangingSavedProfile() throws Exception {
        MockHttpSession session = registerAndLogin("alice", "alice@example.com");
        mockMvc.perform(get("/api/v1/users/me/profile").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson(" ", "valid bio", "default")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Alice", "valid bio", "not-in-catalog")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Alice", "x".repeat(501), "default")))
                .andExpect(status().isBadRequest());

        UserProfile profile = profileRepository.findAll().getFirst();
        assertEquals("alice", profile.getDisplayName());
        assertEquals("", profile.getBio());
        assertEquals("default", profile.getPredefinedImageKey());
    }

    @Test
    void enforcesProfileFieldBoundariesWithoutCreatingProfileOnRejectedUpdates() throws Exception {
        MockHttpSession session = registerAndLogin("alice", "alice@example.com");

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Alice", "bio", "default")))
                .andExpect(status().isForbidden());
        assertEquals(0, profileRepository.count());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("x".repeat(51), "bio", "default")))
                .andExpect(status().isBadRequest());
        assertEquals(0, profileRepository.count());

        String displayName = "x".repeat(50);
        String bio = "y".repeat(500);
        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson(displayName, bio, "terminal")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value(displayName))
                .andExpect(jsonPath("$.bio").value(bio))
                .andExpect(jsonPath("$.predefinedImageKey").value("terminal"));
        assertEquals(1, profileRepository.count());
    }

    @Test
    void requiresAuthenticationAndRejectsUnknownPublicProfile() throws Exception {
        mockMvc.perform(get("/api/v1/users/me/profile"))
                .andExpect(status().isUnauthorized());

        MockHttpSession session = registerAndLogin("alice", "alice@example.com");
        mockMvc.perform(get("/api/v1/users/" + UUID.randomUUID() + "/profile")
                        .session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void returnsTheFixedProfileImageCatalog() throws Exception {
        MockHttpSession session = registerAndLogin("alice", "alice@example.com");

        mockMvc.perform(get("/api/v1/users/profile-images").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("default"))
                .andExpect(jsonPath("$[1]").value("algorithm"))
                .andExpect(jsonPath("$[2]").value("brackets"))
                .andExpect(jsonPath("$[3]").value("binary"))
                .andExpect(jsonPath("$[4]").value("terminal"));
    }

    private MockHttpSession registerAndLogin(String username, String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + username
                                + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isNoContent())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }

    private static String profileJson(String displayName, String bio, String imageKey) {
        return "{\"displayName\":\"" + displayName + "\",\"bio\":\"" + bio
                + "\",\"predefinedImageKey\":\"" + imageKey + "\"}";
    }
}
