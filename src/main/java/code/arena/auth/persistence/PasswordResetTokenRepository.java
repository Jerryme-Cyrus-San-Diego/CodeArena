package code.arena.auth.persistence;

import code.arena.auth.domain.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
            delete from PasswordResetToken token
            where token.tokenHash = :tokenHash
              and token.expiresAt > :now
            """)
    int consumeValidToken(@Param("tokenHash") String tokenHash, @Param("now") Instant now);

    void deleteByAccountId(UUID accountId);
}
