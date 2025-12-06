package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.AuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JpaAuditRepository extends JpaRepository<AuditEntity, UUID> {

    List<AuditEntity> findByRecordId(UUID recordId);

    List<AuditEntity> findByTableName(String table_name);

    List<AuditEntity> findByChangedBy(UUID userId);
}
