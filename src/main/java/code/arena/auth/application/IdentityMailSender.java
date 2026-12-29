package code.arena.auth.application;

public interface IdentityMailSender {

    void sendPasswordReset(String recipient, String token);
}
