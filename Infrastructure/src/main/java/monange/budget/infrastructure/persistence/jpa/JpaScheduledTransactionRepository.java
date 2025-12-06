package monange.budget.infrastructure.persistence.jpa;

import monange.budget.domain.model.ScheduledStatus;
import monange.budget.infrastructure.persistence.entity.ScheduledTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface JpaScheduledTransactionRepository extends JpaRepository<ScheduledTransactionEntity, UUID> {

    List<ScheduledTransactionEntity> findByRuleId(UUID ruleId);

    List<ScheduledTransactionEntity> findByRuleIdAndDate(UUID ruleId, LocalDate date);

    List<ScheduledTransactionEntity> findByStatus(ScheduledStatus status);

    boolean existsByRuleIdAndDate(UUID ruleId, LocalDate date);
}
