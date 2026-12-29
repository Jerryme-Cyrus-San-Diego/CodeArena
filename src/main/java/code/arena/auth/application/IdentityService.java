package code.arena.auth.application;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.auth.domain.PasswordResetToken;
import code.arena.auth.persistence.PasswordResetTokenRepository;
import code.arena.shared.exception.CodeArenaBaseException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class IdentityService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int PASSWORD_MAX_BYTES = 72;

    private final AccountRepository accountRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;
    private final Duration passwordResetTokenTtl;

    public IdentityService(
            AccountRepository accountRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            ApplicationEventPublisher eventPublisher,
            Clock clock,
            @Value("${codearena.identity.password-reset.token-ttl:PT30M}") Duration passwordResetTokenTtl) {
        this.accountRepository = accountRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
        this.passwordResetTokenTtl = passwordResetTokenTtl;
        if (passwordResetTokenTtl.isZero() || passwordResetTokenTtl.isNegative()) {
            throw new IllegalArgumentException("Password reset token TTL must be positive");
        }
    }

    @Transactional
    public Account register(String username, String email, String rawPassword) {
        String canonicalUsername = username.trim().toLowerCase(Locale.ROOT);
        String canonicalEmail = email.trim().toLowerCase(Locale.ROOT);
        ensurePasswordLength(rawPassword);

        if (accountRepository.existsByUsernameIgnoreCaseOrEmailIgnoreCase(canonicalUsername, canonicalEmail)) {
            throw new AccountAlreadyExistsException();
        }

        Account account = new Account(canonicalUsername, canonicalEmail, passwordEncoder.encode(rawPassword),
                Instant.now(clock));
        try {
            return accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException exception) {
            if (isAccountIdentifierConstraint(exception)) {
                throw new AccountAlreadyExistsException(exception);
            }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public Account getAccountByIdentifier(String identifier) {
        String canonicalIdentifier = identifier.trim().toLowerCase(Locale.ROOT);
        return accountRepository.findByUsernameIgnoreCase(canonicalIdentifier)
                .or(() -> accountRepository.findByEmailIgnoreCase(canonicalIdentifier))
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    public static boolean isPasswordLengthSupported(String rawPassword) {
        return rawPassword.getBytes(StandardCharsets.UTF_8).length <= PASSWORD_MAX_BYTES;
    }

    @Transactional
    public void requestPasswordReset(String email) {
        String canonicalEmail = email.trim().toLowerCase(Locale.ROOT);
        accountRepository.findByEmailIgnoreCase(canonicalEmail).ifPresent(this::createAndSendResetToken);
    }

    @Transactional
    public void resetPassword(String rawToken, String rawPassword) {
        ensurePasswordLength(rawPassword);
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(hashToken(rawToken))
                .filter(token -> token.getExpiresAt().isAfter(Instant.now(clock)))
                .orElseThrow(InvalidPasswordResetTokenException::new);

        Instant now = Instant.now(clock);
        if (passwordResetTokenRepository.consumeValidToken(resetToken.getTokenHash(), now) != 1) {
            throw new InvalidPasswordResetTokenException();
        }

        Account account = resetToken.getAccount();
        account.changePassword(passwordEncoder.encode(rawPassword));
        accountRepository.save(account);
        passwordResetTokenRepository.deleteByAccountId(account.getId());
        eventPublisher.publishEvent(new PasswordResetCompleted(account.getId()));
    }

    private void createAndSendResetToken(Account account) {
        passwordResetTokenRepository.deleteByAccountId(account.getId());
        String rawToken = createRawToken();
        passwordResetTokenRepository.saveAndFlush(
                new PasswordResetToken(account, hashToken(rawToken),
                        Instant.now(clock).plus(passwordResetTokenTtl), Instant.now(clock)));
        eventPublisher.publishEvent(new PasswordResetRequested(account.getId(), account.getEmail(), rawToken));
    }

    private static void ensurePasswordLength(String rawPassword) {
        if (!isPasswordLengthSupported(rawPassword)) {
            throw new InvalidPasswordException();
        }
    }

    private static boolean isAccountIdentifierConstraint(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                    && ("uk_arena_account_username".equals(violation.getConstraintName())
                    || "uk_arena_account_email".equals(violation.getConstraintName()))) {
                return true;
            }
        }
        return false;
    }

    private static String createRawToken() {
        byte[] token = new byte[32];
        SECURE_RANDOM.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

    private static String hashToken(String rawToken) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public static class AccountAlreadyExistsException extends CodeArenaBaseException {
        public AccountAlreadyExistsException() {
            super("Username or email is already registered", HttpStatus.CONFLICT);
        }

        public AccountAlreadyExistsException(Throwable cause) {
            super("Username or email is already registered", HttpStatus.CONFLICT, cause);
        }
    }

    public static class InvalidPasswordException extends CodeArenaBaseException {
        public InvalidPasswordException() {
            super("Password exceeds the maximum supported length", HttpStatus.BAD_REQUEST);
        }
    }

    public static class InvalidPasswordResetTokenException extends CodeArenaBaseException {
        public InvalidPasswordResetTokenException() {
            super("Password reset token is invalid or expired", HttpStatus.BAD_REQUEST);
        }
    }
}
