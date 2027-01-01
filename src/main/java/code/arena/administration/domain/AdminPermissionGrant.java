package code.arena.administration.domain;

import code.arena.account.domain.Account;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "arena_admin_permission", uniqueConstraints =
        @UniqueConstraint(name = "uk_arena_admin_permission", columnNames = {"account_id", "permission"}))
@Getter
public class AdminPermissionGrant {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AdminPermission permission;

    @Column(name = "granted_at", nullable = false)
    private Instant grantedAt;

    protected AdminPermissionGrant() {
    }

    public AdminPermissionGrant(Account account, AdminPermission permission, Instant grantedAt) {
        this.id = UUID.randomUUID();
        this.account = account;
        this.permission = permission;
        this.grantedAt = grantedAt;
    }
}
