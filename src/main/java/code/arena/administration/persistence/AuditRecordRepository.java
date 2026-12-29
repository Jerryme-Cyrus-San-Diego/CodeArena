package code.arena.administration.persistence;

import code.arena.administration.domain.AuditRecord;
import org.springframework.data.repository.Repository;

import java.util.UUID;

public interface AuditRecordRepository extends Repository<AuditRecord, UUID> {

    AuditRecord save(AuditRecord record);
}
