package monange.budget.application.usecase.recurrence;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.repository.ScheduledTransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.domain.exception.recurrence.RecurrenceRuleNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateRecurrenceRuleUseCase {

    private final RecurrenceRuleRepository repository;
    private final ScheduledTransactionRepository scheduledTransactionRepository;
    private final GroupPermissionService permissionService;

    @Transactional
    public RecurrenceRule execute(
            UUID id,
            UUID userId,
            UUID categoryId,
            UUID paymentMethodId,
            BigDecimal amount,
            String currency,
            String interval, // can map to RecurrenceInterval
            Integer dayOfMonth,
            LocalDate startDate,
            LocalDate endDate,
            boolean active
    ) {
        RecurrenceRule rule = repository.findById(id)
                .orElseThrow(() -> new RecurrenceRuleNotFoundException("Recurrence rule not found: " + id));

        // Only OWNER, ADMIN, EDITOR can edit
        permissionService.validateCanEdit(rule.getGroupId(), userId);

        // Update fields
        rule = RecurrenceRule.builder()
                .id(rule.getId())
                .groupId(rule.getGroupId())
                .createdBy(rule.getCreatedBy())
                .categoryId(categoryId)
                .paymentMethodId(paymentMethodId)
                .amount(amount)
                .currency(currency.toUpperCase())
                .interval(monange.budget.domain.model.RecurrenceInterval.valueOf(interval))
                .dayOfMonth(dayOfMonth)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .createdAt(rule.getCreatedAt())
                .build();

        rule.validate();

        // Delete future PENDING scheduled transactions
        scheduledTransactionRepository.findByRuleId(rule.getId())
                .stream()
                .filter(s -> s.getStatus() == monange.budget.domain.model.ScheduledStatus.PENDING
                        && !s.getDate().isBefore(LocalDate.now()))
                .forEach(s -> scheduledTransactionRepository.findById(s.getId())
                        .ifPresent(st -> scheduledTransactionRepository.save(
                                monange.budget.domain.model.ScheduledTransaction.builder()
                                        .id(st.getId())
                                        .ruleId(st.getRuleId())
                                        .date(st.getDate())
                                        .amount(st.getAmount())
                                        .status(monange.budget.domain.model.ScheduledStatus.SKIPPED)
                                        .generatedTransactionId(st.getGeneratedTransactionId())
                                        .createdAt(st.getCreatedAt())
                                        .build()
                        )));

        return repository.save(rule);
    }
}
