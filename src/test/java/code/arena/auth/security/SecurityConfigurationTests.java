package code.arena.auth.security;

import code.arena.administration.api.AdministrationController;
import code.arena.administration.api.dto.ModerationActionRequest;
import code.arena.administration.api.dto.ModerationActionResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.DispatcherType;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(SecurityConfigurationTests.TestWebConfiguration.class)
class SecurityConfigurationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @Value("${server.servlet.session.cookie.http-only}")
    private boolean sessionCookieHttpOnly;

    @Value("${server.servlet.session.cookie.secure}")
    private boolean sessionCookieSecure;

    @Value("${server.servlet.session.cookie.same-site}")
    private String sessionCookieSameSite;

    @Test
    void protectsSessionCookieByDefault() {
        assertTrue(sessionCookieHttpOnly);
        assertTrue(sessionCookieSecure);
        assertEquals("lax", sessionCookieSameSite);
    }

    @Test
    void doesNotProvideAnImplicitDefaultAccount() {
        UserDetailsService userDetailsService = applicationContext.getBean(UserDetailsService.class);
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("user"));
    }

    @Test
    void rejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/_test/security/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "participant")
    void allowsAuthenticatedRequestsAndAddsSecurityHeaders() throws Exception {
        mockMvc.perform(get("/_test/security/protected"))
                .andExpect(status().isOk())
                .andExpect(content().string("participant"))
                .andExpect(header().string("Content-Security-Policy",
                        "default-src 'self'; object-src 'none'; frame-ancestors 'none'; base-uri 'self'"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"));
    }

    @Test
    @WithMockUser(username = "participant")
    void rejectsStateChangingRequestsWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/_test/security/change")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("change"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "participant")
    void acceptsStateChangingRequestsWithCsrfToken() throws Exception {
        mockMvc.perform(post("/_test/security/change")
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("change"))
                .andExpect(status().isOk())
                .andExpect(content().string("changed"));
    }

    @Test
    void permitsErrorDispatcherRequestsSoApplicationErrorsAreNotMasked() throws Exception {
        mockMvc.perform(get("/_test/security/error-dispatch")
                        .with(request -> {
                            request.setDispatcherType(DispatcherType.ERROR);
                            return request;
                        }))
                .andExpect(status().isOk())
                .andExpect(content().string("error dispatch reached"));
    }

    @Test
    void appliesModerationContractAuthorityPrincipalAndValidation() throws Exception {
        String validRequest = "{\"targetAccountId\":\"" + UUID.randomUUID()
                + "\",\"actionType\":\"WARN\",\"reason\":\"Repeated abuse\"}";

        mockMvc.perform(post("/api/v1/admin/moderation/actions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isUnauthorized());

        AccountPrincipal roleOnlyAdmin = new AccountPrincipal(
                UUID.randomUUID(), "role-only-admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        mockMvc.perform(post("/api/v1/admin/moderation/actions")
                        .with(csrf())
                        .with(user(roleOnlyAdmin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isForbidden());

        UUID moderatorId = UUID.randomUUID();
        AccountPrincipal moderator = new AccountPrincipal(
                moderatorId, "moderator", "password",
                List.of(new SimpleGrantedAuthority("MODERATION")));
        mockMvc.perform(post("/api/v1/admin/moderation/actions")
                        .with(csrf())
                        .with(user(moderator))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.administratorAccountId").value(moderatorId.toString()));

        mockMvc.perform(post("/api/v1/admin/moderation/actions")
                        .with(csrf())
                        .with(user(moderator))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actionType\":\"WARN\",\"reason\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestWebConfiguration {

        @Bean
        TestSecurityController testSecurityController() {
            return new TestSecurityController();
        }

        @Bean
        TestAdministrationController testAdministrationController() {
            return new TestAdministrationController();
        }
    }

    @RestController
    static class TestSecurityController {

        @GetMapping("/_test/security/protected")
        String protectedResource(org.springframework.security.core.Authentication authentication) {
            return authentication.getName();
        }

        @PostMapping("/_test/security/change")
        String changeResource() {
            return "changed";
        }

        @GetMapping("/_test/security/error-dispatch")
        String errorDispatchResource() {
            return "error dispatch reached";
        }

    }

    @RestController
    static class TestAdministrationController implements AdministrationController {

        @Override
        public ModerationActionResponse recordModerationAction(
                AccountPrincipal principal, ModerationActionRequest request) {
            return new ModerationActionResponse(
                    UUID.randomUUID(), principal.getAccountId(), request.targetAccountId(),
                    request.actionType(), Instant.now());
        }
    }
}
