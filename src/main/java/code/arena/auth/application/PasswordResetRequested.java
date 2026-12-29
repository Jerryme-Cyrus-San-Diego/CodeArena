package code.arena.auth.application;

import java.util.UUID;

public record PasswordResetRequested(UUID accountId, String recipient, String token) {

    @Override
    public String toString() {
        return "PasswordResetRequested[accountId=" + accountId + ", recipient=[REDACTED], token=[REDACTED]]";
    }
}
