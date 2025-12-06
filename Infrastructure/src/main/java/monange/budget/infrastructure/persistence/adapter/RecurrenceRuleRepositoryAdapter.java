package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.infrastructure.persistence.jpa.JpaRecurrenceRuleRepository;
import monange.budget.infrastructure.persistence.mapper.RecurrenceRuleMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RecurrenceRuleRepositoryAdapter implements RecurrenceRuleRepository {

    private final JpaRecurrenceRuleRepository jpaRepository;
    private final RecurrenceRuleMapper mapper;

    public RecurrenceRuleRepositoryAdapter(JpaRecurrenceRuleRepository jpaRepository,
                                           RecurrenceRuleMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public RecurrenceRule save(RecurrenceRule rule) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(rule)));
    }

    @Override
    public Optional<RecurrenceRule> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<RecurrenceRule> findByGroupId(UUID groupId) {
        return jpaRepository.findByGroupId(groupId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<RecurrenceRule> findByActive(boolean active) {
        return jpaRepository.findByActive(active).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}

