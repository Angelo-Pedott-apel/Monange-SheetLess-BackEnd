package monange.budget.application.usecase.recurrence;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.domain.exception.recurrence.RecurrenceRuleNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetRecurrenceRuleByIdUseCase {

    private final RecurrenceRuleRepository repository;
    private final GroupPermissionService permissionService;

    public RecurrenceRule execute(UUID id, UUID userId) {
        RecurrenceRule rule = repository.findById(id)
                .orElseThrow(() -> new RecurrenceRuleNotFoundException("Recurrence rule not found: " + id));

        // Check membership: any role can view
        permissionService.validateMembership(rule.getGroupId(), userId);

        return rule;
    }
}
