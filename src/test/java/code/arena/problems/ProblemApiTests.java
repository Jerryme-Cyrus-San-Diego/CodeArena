package code.arena.problems;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.administration.domain.AdminPermission;
import code.arena.administration.domain.AdminPermissionGrant;
import code.arena.administration.persistence.AdminPermissionGrantRepository;
import code.arena.problems.domain.Problem;
import code.arena.problems.domain.ProblemPublicationStatus;
import code.arena.problems.persistence.ProblemRepository;
import code.arena.problems.persistence.ProblemReviewRepository;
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

import java.time.Instant;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProblemApiTests {

    private static final String HIDDEN_INPUT = "hidden_case_secret_9281";
    private static final String HIDDEN_OUTPUT = "hidden_expected_secret_2746";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AdminPermissionGrantRepository adminPermissionGrantRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private ProblemReviewRepository problemReviewRepository;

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
        jdbcTemplate.update("DELETE FROM arena_audit_record");
        jdbcTemplate.update("DELETE FROM password_reset_token");
        adminPermissionGrantRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void authoringReviewAndPublicationNeverExposeHiddenCasesToParticipants() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("DRAFT"))
                .andExpect(jsonPath("$.hiddenTestCases[0].input").value(HIDDEN_INPUT))
                .andReturn();
        UUID problemId = UUID.fromString(jsonPathValue(created, "id"));
        Account author = accountRepository.findByUsernameIgnoreCase("author").orElseThrow();

        mockMvc.perform(get("/api/v1/problems/" + problemId).session(authorSession))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/submissions")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submissionJson(problemId)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("PENDING_REVIEW"));

        MockHttpSession reviewerSession = createReviewerSession();
        mockMvc.perform(get("/api/v1/admin/problems/" + problemId).session(reviewerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hiddenTestCases[0].input").value(HIDDEN_INPUT));

        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\",\"feedback\":\"Approved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("PUBLISHED"));

        mockMvc.perform(get("/api/v1/problems/" + problemId).session(authorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.samples[0].input").value("sample_input"))
                .andExpect(jsonPath("$.hints[0]").value("Consider a running total."))
                .andExpect(jsonPath("$.hiddenTestCases").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(HIDDEN_INPUT))))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(HIDDEN_OUTPUT))));

        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("page", "0")
                        .param("size", "10")
                        .param("difficulty", "easy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(problemId.toString()))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(HIDDEN_INPUT))));

        MvcResult submitted = mockMvc.perform(post("/api/v1/submissions")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submissionJson(problemId)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.sourceCode").doesNotExist())
                .andReturn();
        UUID submissionId = UUID.fromString(jsonPathValue(submitted, "id"));
        mockMvc.perform(get("/api/v1/submissions").session(authorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(submissionId.toString()))
                .andExpect(jsonPath("$.items[0].sourceCode").doesNotExist());
        mockMvc.perform(get("/api/v1/submissions/" + submissionId).session(authorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceCode").value("public class Main { public static void main(String[] args) { System.out.println(\"ok\"); } }"));
        mockMvc.perform(get("/api/v1/submissions/" + submissionId)
                        .session(registerAndLogin("other", "other@example.com")))
                .andExpect(status().isNotFound());
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM arena_judging_outbox", Integer.class));

        assertEquals(1, problemReviewRepository.findByProblemIdOrderByCreatedAtAsc(problemId).size());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM arena_audit_record WHERE actor_account_id = ?",
                Integer.class,
                accountRepository.findByUsernameIgnoreCase("reviewer").orElseThrow().getId()));
        assertEquals(author.getId(), problemRepository.findById(problemId).orElseThrow().getAuthorAccountId());
    }

    @Test
    void rejectedProblemCanBeEditedAndResubmittedWithReviewHistoryRetained() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum")))
                .andExpect(status().isOk())
                .andReturn();
        UUID problemId = UUID.fromString(jsonPathValue(created, "id"));
        MockHttpSession reviewerSession = createReviewerSession();

        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"REJECT\",\"feedback\":\"Add another sample.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("REJECTED"))
                .andExpect(jsonPath("$.reviews.length()").value(1));

        mockMvc.perform(put("/api/v1/problems/" + problemId)
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum revised")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("REJECTED"))
                .andExpect(jsonPath("$.title").value("Array sum revised"));
        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\",\"feedback\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("PUBLISHED"))
                .andExpect(jsonPath("$.reviews.length()").value(2));
    }

    @Test
    void enforcesAuthorAndReviewerBoundariesAndPublishedImmutability() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum")))
                .andExpect(status().isOk())
                .andReturn();
        UUID problemId = UUID.fromString(jsonPathValue(created, "id"));
        MockHttpSession otherSession = registerAndLogin("other", "other@example.com");

        mockMvc.perform(put("/api/v1/problems/" + problemId)
                        .session(otherSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Hijacked title")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/admin/problems/" + problemId).session(otherSession))
                .andExpect(status().isForbidden());

        MockHttpSession reviewerSession = createReviewerSession();
        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\",\"feedback\":\"Approved\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/problems/" + problemId)
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Published edit")))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/archive")
                        .session(reviewerSession)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationStatus").value("ARCHIVED"));
        mockMvc.perform(get("/api/v1/problems/" + problemId).session(authorSession))
                .andExpect(status().isNotFound());
    }

    @Test
    void validatesProblemPayloadAndPaginationWithoutEchoingSubmittedCases() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Bad", HIDDEN_INPUT).replace("\"difficulty\":\"EASY\"", "\"difficulty\":\"BOGUS\"")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(HIDDEN_INPUT))));

        mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Bad", HIDDEN_INPUT)
                                .replace("\"timeLimitMillis\":2000", "\"timeLimitMillis\":0")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Bad", HIDDEN_INPUT)
                                .replace("\"memoryLimitBytes\":268435456", "\"memoryLimitBytes\":-1")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Bad", HIDDEN_INPUT)
                                .replace("\"hiddenTestCases\":[{\"input\":\"" + HIDDEN_INPUT
                                        + "\",\"expectedOutput\":\"" + HIDDEN_OUTPUT + "\"}]",
                                        "\"hiddenTestCases\":[]")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(HIDDEN_INPUT))));

        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("size", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("difficulty", "impossible"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/problems")
                        .session(authorSession)
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }

    @Test
    void keepsRejectedReviewPendingWhenFeedbackIsInvalidAndRejectsDuplicateSubmission() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum")))
                .andExpect(status().isOk())
                .andReturn();
        UUID problemId = UUID.fromString(jsonPathValue(created, "id"));
        MockHttpSession reviewerSession = createReviewerSession();

        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/problems/" + problemId + "/submit-for-review")
                        .session(authorSession)
                        .with(csrf()))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"REJECT\",\"feedback\":\"   \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/admin/problems/" + problemId + "/reviews")
                        .session(reviewerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":null,\"feedback\":\"feedback\"}"))
                .andExpect(status().isBadRequest());

        assertEquals(ProblemPublicationStatus.PENDING_REVIEW,
                problemRepository.findById(problemId).orElseThrow().getPublicationStatus());
        assertEquals(0, problemReviewRepository.count());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM arena_audit_record", Integer.class));
    }

    @Test
    void onlyReviewersCanReadHiddenCasesAndAnonymousUsersCannotBrowse() throws Exception {
        MockHttpSession authorSession = registerAndLogin("author", "author@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/problems")
                        .session(authorSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("Array sum")))
                .andExpect(status().isOk())
                .andReturn();
        UUID problemId = UUID.fromString(jsonPathValue(created, "id"));

        mockMvc.perform(get("/api/v1/problems"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/problems/" + problemId).session(authorSession))
                .andExpect(status().isForbidden());
    }

    private MockHttpSession createReviewerSession() throws Exception {
        register("reviewer", "reviewer@example.com");
        Account reviewer = accountRepository.findByUsernameIgnoreCase("reviewer").orElseThrow();
        adminPermissionGrantRepository.save(new AdminPermissionGrant(
                reviewer, AdminPermission.PROBLEM_REVIEW, Instant.now()));
        return login("reviewer");
    }

    private MockHttpSession registerAndLogin(String username, String email) throws Exception {
        register(username, email);
        return login(username);
    }

    private void register(String username, String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isCreated());
    }

    private MockHttpSession login(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + username
                                + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isNoContent())
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }

    private static String problemJson(String title) {
        return problemJson(title, HIDDEN_INPUT);
    }

    private static String submissionJson(UUID problemId) {
        return """
                {"problemId":"%s","sourceCode":"public class Main { public static void main(String[] args) { System.out.println(\\\"ok\\\"); } }","language":"JAVA"}
                """.formatted(problemId);
    }

    private static String problemJson(String title, String hiddenInput) {
        return """
                {
                  "title":"%s",
                  "description":"Add the input values and return their sum.",
                  "inputFormat":"Two integers",
                  "outputFormat":"One integer",
                  "constraints":"Values fit in a signed 32-bit integer.",
                  "difficulty":"EASY",
                  "timeLimitMillis":2000,
                  "memoryLimitBytes":268435456,
                  "samples":[{"input":"sample_input","expectedOutput":"sample_output"}],
                  "hiddenTestCases":[{"input":"%s","expectedOutput":"%s"}],
                  "hints":["Consider a running total."]
                }
                """.formatted(title, hiddenInput, HIDDEN_OUTPUT);
    }

    private String jsonPathValue(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(field) + "\":\"([^\"]+)\"")
                .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Response does not contain JSON string field: " + field);
        }
        return matcher.group(1);
    }
}
