package code.arena.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;

@Entity
@Table(name = "arena_account", uniqueConstraints = {
        @UniqueConstraint(name = "uk_arena_account_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_arena_account_email", columnNames = "email")
})
@Getter
public class Account {

    @Id
    private UUID id;

    @Column(nullable = false, length = 32)
    private String username;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AccountRole role;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Account() {
    }

    public Account(String username, String email, String passwordHash, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = AccountRole.USER;
        this.createdAt = createdAt;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
