package code.arena.auth.application;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordResetRequestedTests {

    @Test
    void toStringRedactsRecipientAndResetToken() {
        PasswordResetRequested event = new PasswordResetRequested(
                UUID.randomUUID(), "private@example.com", "secret-reset-token");

        String representation = event.toString();

        assertTrue(representation.contains("[REDACTED]"));
        assertFalse(representation.contains("private@example.com"));
        assertFalse(representation.contains("secret-reset-token"));
    }
}
