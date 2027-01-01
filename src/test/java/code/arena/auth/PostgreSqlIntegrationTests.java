package code.arena.auth;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.administration.domain.AdminPermission;
import code.arena.administration.domain.AdminPermissionGrant;
import code.arena.administration.domain.AuditRecord;
import code.arena.administration.persistence.AdminPermissionGrantRepository;
import code.arena.administration.persistence.AuditRecordRepository;
import code.arena.auth.application.AccountUserDetailsService;
import code.arena.problems.persistence.HintRepository;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemReviewRepository;
import code.arena.problems.persistence.ProblemTestCaseRepository;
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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
    private ProblemRepository problemRepository;

    @Autowired
    private ProblemTestCaseRepository problemTestCaseRepository;

    @Autowired
    private ProblemReviewRepository problemReviewRepository;

    @Autowired
    private HintRepository hintRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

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
        problemReviewRepository.deleteAll();
        hintRepository.deleteAll();
        problemTestCaseRepository.deleteAll();
        problemRepository.deleteAll();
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

    @Test
    void persistsProblemReviewAndAuditWhileKeepingHiddenCasesOutOfPublicResponses() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("proposer", "proposer@example.com")))
                .andExpect(status().isCreated());
        MockHttpSession proposerSession = login("proposer");
        String hiddenInput = "postgres_hidden_secret_582";
        String proposal = """
                {
                  "title":"Postgres problem",
                  "description":"Add the two values.",
                  "inputFormat":"Two integers",
                  "outputFormat":"Their sum",
                  "constraints":"32-bit integers",
                  "difficulty":"MEDIUM",
                  "timeLimitMillis":2000,
                  "memoryLimitBytes":268435456,
                  "samples":[{"input":"1 2","expectedOutput":"3"}],
                  "hiddenTestCases":[{"input":"%s","expectedOutput":"6"}],
                  "hints":["Use addition."]
                }
                """.formatted(hiddenInput);
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(proposerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(proposal))
                .andExpect(status().isOk())
                .andReturn();
        Matcher idMatcher = Pattern.compile("\"id\":\"([^\"]+)\"")
                .matcher(created.getResponse().getContentAsString());
        if (!idMatcher.find()) {
            throw new AssertionError("Problem response did not contain an id");
        }
        String problemId = idMatcher.group(1);

        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(proposerSession)
                        .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("pgreviewer", "pgreviewer@example.com")))
                .andExpect(status().isCreated());
        Account reviewer = accountRepository.findByUsernameIgnoreCase("pgreviewer").orElseThrow();
        adminPermissionGrantRepository.save(
                new AdminPermissionGrant(reviewer, AdminPermission.PROBLEM_REVIEW, Instant.now()));
        MockHttpSession reviewerSession = login("pgreviewer");
        mockMvc.perform(get("/api/v1/admin/problems/" + problemId).session(reviewerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hiddenTestCases[0].input").value(hiddenInput));

        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\",\"feedback\":\"Approved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("PUBLISHED"));
        mockMvc.perform(get("/api/v1/problems/" + problemId).session(proposerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.samples[0].input").value("1 2"))
                .andExpect(jsonPath("$.hiddenTestCases").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(hiddenInput))));

        assertEquals(1, problemReviewRepository.count());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM arena_audit_record WHERE action = 'PROBLEM_APPROVED'", Integer.class));

        mockMvc.perform(post("/api/v1/submissions")
                        .session(proposerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"problemId":"%s","sourceCode":"public class Main { public static void main(String[] args) { System.out.println(3); } }","language":"JAVA"}
                                """.formatted(problemId)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.sourceCode").doesNotExist());
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM arena_submission", Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM arena_judging_outbox", Integer.class));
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
