package code.arena.auth;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.auth.domain.PasswordResetToken;
import code.arena.auth.persistence.PasswordResetTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IdentityApiTests {

    private static final String PASSWORD = "correct-horse-battery";
    private static final String RESET_TOKEN_PATTERN = "#token=([^\\s&]+)";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionAuthenticationStrategy sessionAuthenticationStrategy;

    @MockitoBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void clearDatabase() {
        passwordResetTokenRepository.deleteAll();
        accountRepository.deleteAll();
        reset(javaMailSender);
    }

    @Test
    void providesCsrfTokenForAnonymousBrowserClients() throws Exception {
        MvcResult csrf = mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.headerName").isNotEmpty())
                .andReturn();

        String responseBody = csrf.getResponse().getContentAsString();
        String token = extractJsonString(responseBody, "token");
        String headerName = extractJsonString(responseBody, "headerName");
        MockHttpSession session = (MockHttpSession) csrf.getRequest().getSession(false);
        assertNotNull(session);

        mockMvc.perform(post("/api/v1/auth/register")
                        .session(session)
                        .header(headerName, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("csrfuser", "csrf@example.com", PASSWORD)))
                .andExpect(status().isCreated());
    }

    @Test
    void registersCanonicalAccountWithEncodedPasswordAndUserRole() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("ArenaUser", "Arena@Example.com", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("arenauser"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Account account = accountRepository.findByUsernameIgnoreCase("arenauser").orElseThrow();
        assertEquals("arena@example.com", account.getEmail());
        assertEquals("USER", account.getRole().name());
        assertNotEquals(PASSWORD, account.getPasswordHash());
        assertTrue(passwordEncoder.matches(PASSWORD, account.getPasswordHash()));
    }

    @Test
    void rejectsDuplicateUsernameIgnoringCase() throws Exception {
        register("arenauser", "first@example.com", PASSWORD);

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("ArenaUser", "second@example.com", PASSWORD)))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        register("firstuser", "first@example.com", PASSWORD);

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("seconduser", "FIRST@example.com", PASSWORD)))
                .andExpect(status().isConflict());
    }

    @Test
    void validatesRegistrationFieldsAndPasswordByteLimit() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("x", "invalid-email", "short")))
                .andExpect(status().isBadRequest());

        String tooLongUtf8Password = "é".repeat(37);
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("validuser", "valid@example.com", tooLongUtf8Password)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRegistrationWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("arenauser", "arena@example.com", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void authenticatesByUsernameOrEmailAndInvalidatesSessionOnLogout() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);
        MockHttpSession anonymousSession = new MockHttpSession();

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .session(anonymousSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("ARENA@EXAMPLE.COM", PASSWORD)))
                .andExpect(status().isNoContent())
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);

        mockMvc.perform(get("/api/v1/auth/session").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("arenauser"));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());

        mockMvc.perform(get("/api/v1/auth/session"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void appliesSessionFixationProtectionOnAuthentication() {
        MockHttpServletRequest request = spy(new MockHttpServletRequest());
        MockHttpSession session = (MockHttpSession) request.getSession(true);
        request.setRequestedSessionId(session.getId());
        request.setRequestedSessionIdValid(true);

        sessionAuthenticationStrategy.onAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("arenauser", "", java.util.List.of()),
                request,
                new MockHttpServletResponse());

        verify(request, times(1)).changeSessionId();
    }

    @Test
    void rejectsInvalidCredentialsWithoutRevealingAccountDetails() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("missing@example.com", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username/email or password"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("arenauser", "incorrect-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username/email or password"));
    }

    @Test
    void authenticatesByUsername() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("ArenaUser", PASSWORD)))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsLoginPasswordExceedingBcryptByteLimitWithoutInternalError() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("arenauser", "é".repeat(37))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username/email or password"));
    }

    @Test
    void returnsSameRecoveryResponseForUnknownEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/password-recovery")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"unknown@example.com\"}"))
                .andExpect(status().isAccepted());

        verify(javaMailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void resetsPasswordWithHashedSingleUseToken() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);
        mockMvc.perform(post("/api/v1/auth/password-recovery")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ARENA@example.com\"}"))
                .andExpect(status().isAccepted());

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender, timeout(3000)).send(messageCaptor.capture());
        String rawToken = extractResetToken(messageCaptor.getValue().getText());
        PasswordResetToken storedToken = passwordResetTokenRepository.findAll().getFirst();
        assertNotEquals(rawToken, storedToken.getTokenHash());
        assertTrue(storedToken.getExpiresAt().isAfter(Instant.now()));

        mockMvc.perform(post("/api/v1/auth/password-reset")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + rawToken + "\",\"newPassword\":\"new-correct-password\"}"))
                .andExpect(status().isNoContent());

        Account account = accountRepository.findByUsernameIgnoreCase("arenauser").orElseThrow();
        assertTrue(passwordEncoder.matches("new-correct-password", account.getPasswordHash()));
        assertTrue(passwordResetTokenRepository.findAll().isEmpty());

        mockMvc.perform(post("/api/v1/auth/password-reset")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + rawToken + "\",\"newPassword\":\"another-new-password\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownAndExpiredResetTokens() throws Exception {
        mockMvc.perform(post("/api/v1/auth/password-reset")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + "a".repeat(43)
                                + "\",\"newPassword\":\"new-correct-password\"}"))
                .andExpect(status().isBadRequest());

        Account account = register("arenauser", "arena@example.com", PASSWORD);
        String rawToken = "b".repeat(43);
        passwordResetTokenRepository.save(new PasswordResetToken(
                account, sha256(rawToken), Instant.now().minusSeconds(1), Instant.now().minusSeconds(60)));

        mockMvc.perform(post("/api/v1/auth/password-reset")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + rawToken
                                + "\",\"newPassword\":\"new-correct-password\"}"))
                .andExpect(status().isBadRequest());
        assertTrue(passwordEncoder.matches(PASSWORD, accountRepository.findById(account.getId())
                .orElseThrow().getPasswordHash()));
    }

    @Test
    void recoveryEmailFailureDoesNotRevealAccountExistence() throws Exception {
        register("arenauser", "arena@example.com", PASSWORD);
        doThrow(new org.springframework.mail.MailSendException("SMTP unavailable"))
                .when(javaMailSender).send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/v1/auth/password-recovery")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"arena@example.com\"}"))
                .andExpect(status().isAccepted());
        verify(javaMailSender, timeout(3000)).send(any(SimpleMailMessage.class));
        assertEquals(1, passwordResetTokenRepository.findAll().size());
    }

    @Test
    void rejectsInvalidRecoveryEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/password-recovery")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    private Account register(String username, String email, String password) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(username, email, password)))
                .andExpect(status().isCreated());
        return accountRepository.findByUsernameIgnoreCase(username).orElseThrow();
    }

    private static String registrationJson(String username, String email, String password) {
        return "{\"username\":\"" + username + "\",\"email\":\"" + email
                + "\",\"password\":\"" + password + "\"}";
    }

    private static String loginJson(String identifier, String password) {
        return "{\"identifier\":\"" + identifier + "\",\"password\":\"" + password + "\"}";
    }

    private static String extractResetToken(String message) {
        Matcher matcher = Pattern.compile(RESET_TOKEN_PATTERN).matcher(message);
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    private static String extractJsonString(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(json);
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    private static String sha256(String value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8)));
    }
}
