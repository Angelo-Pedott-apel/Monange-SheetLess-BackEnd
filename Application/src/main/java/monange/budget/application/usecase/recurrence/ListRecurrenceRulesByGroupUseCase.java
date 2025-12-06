package monange.budget.application.usecase.recurrence;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListRecurrenceRulesByGroupUseCase {

    private final RecurrenceRuleRepository repository;
    private final GroupPermissionService permissionService;

    public List<RecurrenceRule> execute(UUID groupId, UUID userId) {
        // Check membership
        permissionService.validateMembership(groupId, userId);
        return repository.findByGroupId(groupId);
    }
}
