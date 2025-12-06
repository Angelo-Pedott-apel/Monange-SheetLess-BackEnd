package monange.budget.domain.repository;

import monange.budget.domain.model.RecurrenceRule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RecurrenceRule entity
 */
public interface RecurrenceRuleRepository {

    RecurrenceRule save(RecurrenceRule rule);

    Optional<RecurrenceRule> findById(UUID id);

    List<RecurrenceRule> findByGroupId(UUID groupId);

    List<RecurrenceRule> findByActive(boolean active);

    void deleteById(UUID id);
}
