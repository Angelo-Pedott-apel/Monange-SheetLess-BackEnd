package monange.budget.domain.repository;

import monange.budget.domain.model.Audit;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Audit entity
 */
public interface AuditRepository {

    Audit save(Audit audit);

    List<Audit> findByRecordId(UUID recordId);

    List<Audit> findByTableName(String tableName);

    List<Audit> findByChangedBy(UUID userId);
}
