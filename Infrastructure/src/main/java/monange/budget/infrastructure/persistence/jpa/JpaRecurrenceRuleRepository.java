package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.RecurrenceRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JpaRecurrenceRuleRepository extends JpaRepository<RecurrenceRuleEntity, UUID> {

    List<RecurrenceRuleEntity> findByGroupId(UUID groupId);

    List<RecurrenceRuleEntity> findByActive(boolean active);
}