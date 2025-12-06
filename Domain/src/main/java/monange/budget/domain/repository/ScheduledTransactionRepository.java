package monange.budget.domain.repository;

import monange.budget.domain.model.ScheduledStatus;
import monange.budget.domain.model.ScheduledTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ScheduledTransaction entity
 */
public interface ScheduledTransactionRepository {

    ScheduledTransaction save(ScheduledTransaction scheduled);

    Optional<ScheduledTransaction> findById(UUID id);

    List<ScheduledTransaction> findByRuleId(UUID ruleId);

    List<ScheduledTransaction> findByRuleIdAndDate(UUID ruleId, LocalDate date);

    List<ScheduledTransaction> findByStatus(ScheduledStatus status);

    boolean existsByRuleIdAndDate(UUID ruleId, LocalDate date);
}
