package monange.budget.application.usecase.recurrence;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.model.RecurrenceInterval;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateRecurrenceRuleUseCase {

    private final RecurrenceRuleRepository repository;
    private final GroupPermissionService permissionService;

    @Transactional
    public RecurrenceRule execute(
            UUID groupId,
            UUID createdBy,
            UUID categoryId,
            UUID paymentMethodId,
            BigDecimal amount,
            String currency,
            RecurrenceInterval interval,
            Integer dayOfMonth,
            LocalDate startDate,
            LocalDate endDate,
            boolean active
    ) {
        // Authorization: only OWNER, ADMIN, EDITOR can create
        permissionService.validateCanEdit(groupId, createdBy);

        RecurrenceRule rule = RecurrenceRule.builder()
                .id(UUID.randomUUID())
                .groupId(groupId)
                .createdBy(createdBy)
                .categoryId(categoryId)
                .paymentMethodId(paymentMethodId)
                .amount(amount)
                .currency(currency.toUpperCase())
                .interval(interval)
                .dayOfMonth(dayOfMonth)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .createdAt(java.time.Instant.now())
                .build();

        rule.validate();

        return repository.save(rule);
    }
}
