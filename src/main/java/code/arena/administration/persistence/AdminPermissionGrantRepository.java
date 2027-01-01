package code.arena.administration.persistence;

import code.arena.administration.domain.AdminPermission;
import code.arena.administration.domain.AdminPermissionGrant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AdminPermissionGrantRepository extends JpaRepository<AdminPermissionGrant, UUID> {

    @Query("select grant.permission from AdminPermissionGrant grant where grant.account.id = :accountId")
    List<AdminPermission> findPermissionsByAccountId(@Param("accountId") UUID accountId);
}
