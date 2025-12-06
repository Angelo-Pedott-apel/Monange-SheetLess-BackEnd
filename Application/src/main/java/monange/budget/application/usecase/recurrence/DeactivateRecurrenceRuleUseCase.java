package monange.budget.application.usecase.recurrence;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.domain.exception.recurrence.RecurrenceRuleNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeactivateRecurrenceRuleUseCase {

    private final RecurrenceRuleRepository repository;
    private final GroupPermissionService permissionService;

    @Transactional
    public RecurrenceRule execute(UUID id, UUID userId) {
        RecurrenceRule rule = repository.findById(id)
                .orElseThrow(() -> new RecurrenceRuleNotFoundException("Recurrence rule not found: " + id));

        permissionService.validateCanEdit(rule.getGroupId(), userId);

        rule = RecurrenceRule.builder()
                .id(rule.getId())
                .groupId(rule.getGroupId())
                .createdBy(rule.getCreatedBy())
                .categoryId(rule.getCategoryId())
                .paymentMethodId(rule.getPaymentMethodId())
                .amount(rule.getAmount())
                .currency(rule.getCurrency())
                .interval(rule.getInterval())
                .dayOfMonth(rule.getDayOfMonth())
                .startDate(rule.getStartDate())
                .endDate(rule.getEndDate())
                .active(false)
                .createdAt(rule.getCreatedAt())
                .build();

        return repository.save(rule);
    }
}
