package code.arena.auth;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.administration.domain.AdminPermission;
import code.arena.administration.domain.AdminPermissionGrant;
import code.arena.administration.domain.AuditRecord;
import code.arena.administration.persistence.AdminPermissionGrantRepository;
import code.arena.administration.persistence.AuditRecordRepository;
import code.arena.auth.application.AccountUserDetailsService;
import code.arena.users.persistence.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgres-test")
@Testcontainers(disabledWithoutDocker = true)
class PostgreSqlIntegrationTests {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.docker.compose.enabled", () -> false);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AdminPermissionGrantRepository adminPermissionGrantRepository;

    @Autowired
    private AuditRecordRepository auditRecordRepository;

    @Autowired
    private AccountUserDetailsService accountUserDetailsService;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void clearDatabase() {
        userProfileRepository.deleteAll();
        jdbcTemplate.update("DELETE FROM password_reset_token");
        jdbcTemplate.update("DELETE FROM arena_audit_record");
        accountRepository.deleteAll();
    }

    @Test
    void runsIdentityAndAdministrationPersistenceAgainstPostgres() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("pguser", "pguser@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("pguser", "other@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("CONFLICT"));

        assertEquals(1, accountRepository.count());

        Account account = accountRepository.findByUsernameIgnoreCase("pguser").orElseThrow();
        adminPermissionGrantRepository.save(
                new AdminPermissionGrant(account, AdminPermission.MODERATION, Instant.now()));
        assertTrue(accountUserDetailsService.loadUserByUsername("pguser").getAuthorities().stream()
                .anyMatch(authority -> "MODERATION".equals(authority.getAuthority())));

        auditRecordRepository.save(new AuditRecord(
                account, "ACCOUNT_WARNED", "ACCOUNT", "target-account", "Repeated abuse", Instant.now()));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM arena_audit_record", Integer.class));

        assertEquals(0, userProfileRepository.count());
        MockHttpSession ownerSession = login("pguser");
        mockMvc.perform(get("/api/v1/users/me/profile").session(ownerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("pguser"))
                .andExpect(jsonPath("$.predefinedImageKey").value("default"));
        assertEquals(1, userProfileRepository.count());

        mockMvc.perform(put("/api/v1/users/me/profile")
                        .session(ownerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\" \",\"bio\":\"bio\","
                                + "\"predefinedImageKey\":\"invalid\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("pgviewer", "pgviewer@example.com")))
                .andExpect(status().isCreated());
        MockHttpSession viewerSession = login("pgviewer");
        mockMvc.perform(get("/api/v1/users/" + account.getId() + "/profile")
                        .session(viewerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("pguser"))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    private static String registrationJson(String username, String email) {
        return "{\"username\":\"" + username + "\",\"email\":\"" + email
                + "\",\"password\":\"correct-horse-battery\"}";
    }

    private MockHttpSession login(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + username
                                + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isNoContent())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
