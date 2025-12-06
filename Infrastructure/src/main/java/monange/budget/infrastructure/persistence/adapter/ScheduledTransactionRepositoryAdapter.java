package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.ScheduledStatus;
import monange.budget.domain.model.ScheduledTransaction;
import monange.budget.domain.repository.ScheduledTransactionRepository;
import monange.budget.infrastructure.persistence.jpa.JpaScheduledTransactionRepository;
import monange.budget.infrastructure.persistence.mapper.ScheduledTransactionMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ScheduledTransactionRepositoryAdapter implements ScheduledTransactionRepository {

    private final JpaScheduledTransactionRepository jpaRepository;
    private final ScheduledTransactionMapper mapper;

    public ScheduledTransactionRepositoryAdapter(JpaScheduledTransactionRepository jpaRepository,
                                                 ScheduledTransactionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ScheduledTransaction save(ScheduledTransaction scheduled) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(scheduled)));
    }

    @Override
    public Optional<ScheduledTransaction> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<ScheduledTransaction> findByRuleId(UUID ruleId) {
        return jpaRepository.findByRuleId(ruleId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ScheduledTransaction> findByRuleIdAndDate(UUID ruleId, LocalDate date) {
        return jpaRepository.findByRuleIdAndDate(ruleId, date)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ScheduledTransaction> findByStatus(ScheduledStatus status) {
        return jpaRepository.findByStatus(status)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByRuleIdAndDate(UUID ruleId, LocalDate date) {
        return jpaRepository.existsByRuleIdAndDate(ruleId, date);
    }
}
