package code.arena.shared.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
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

    @TestConfiguration(proxyBeanMethods = false)
    static class TestWebConfiguration {

        @Bean
        TestSecurityController testSecurityController() {
            return new TestSecurityController();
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
    }
}
