package code.arena.auth.infrastructure;

import code.arena.auth.application.IdentityMailSender;
import code.arena.auth.application.PasswordResetRequested;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class SmtpIdentityMailSender implements IdentityMailSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmtpIdentityMailSender.class);

    private final JavaMailSender javaMailSender;
    private final TaskExecutor identityMailExecutor;
    private final String fromAddress;
    private final String passwordResetUrl;

    public SmtpIdentityMailSender(
            JavaMailSender javaMailSender,
            TaskExecutor identityMailExecutor,
            @Value("${codearena.identity.mail.from}") String fromAddress,
            @Value("${codearena.identity.password-reset.url}") String passwordResetUrl) {
        this.javaMailSender = javaMailSender;
        this.identityMailExecutor = identityMailExecutor;
        this.fromAddress = fromAddress;
        this.passwordResetUrl = passwordResetUrl;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendPasswordReset(PasswordResetRequested event) {
        try {
            identityMailExecutor.execute(() -> deliverPasswordReset(event));
        } catch (TaskRejectedException exception) {
            LOGGER.error("Password reset email queue is full for account id {} ({})",
                    event.accountId(), exception.getClass().getSimpleName());
        }
    }

    private void deliverPasswordReset(PasswordResetRequested event) {
        try {
            sendPasswordReset(event.recipient(), event.token());
        } catch (org.springframework.mail.MailException exception) {
            LOGGER.error("Password reset email delivery failed for account id {} ({})",
                    event.accountId(), exception.getClass().getSimpleName());
        }
    }

    @Override
    public void sendPasswordReset(String recipient, String token) {
        String resetUrl = UriComponentsBuilder.fromUriString(passwordResetUrl)
                .fragment("token=" + token)
                .build()
                .toUriString();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipient);
        message.setSubject("Reset your CodeArena password");
        message.setText("Use this link to reset your password. It expires after a short time:\n" + resetUrl);
        javaMailSender.send(message);
    }
}
