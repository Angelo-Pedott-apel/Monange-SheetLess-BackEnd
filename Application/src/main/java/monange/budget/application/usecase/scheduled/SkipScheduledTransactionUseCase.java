package monange.budget.application.usecase.scheduled;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.exception.recurrence.RecurrenceRuleNotFoundException;
import monange.budget.domain.model.Group;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.model.ScheduledStatus;
import monange.budget.domain.model.ScheduledTransaction;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.repository.RecurrenceRuleRepository;
import monange.budget.domain.repository.ScheduledTransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.domain.exception.scheduled.ScheduledTransactionNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SkipScheduledTransactionUseCase {

    private final ScheduledTransactionRepository scheduledRepository;
    private final GroupPermissionService permissionService;
    private final RecurrenceRuleRepository recurrenceRuleRepository;
    private final GroupRepository groupRepository;

    @Transactional
    public ScheduledTransaction execute(UUID scheduledId, UUID userId) {
        ScheduledTransaction scheduled = scheduledRepository.findById(scheduledId)
                .orElseThrow(() -> new ScheduledTransactionNotFoundException("Scheduled transaction not found: " + scheduledId));
        UUID recurrenceId = scheduled.getRuleId();

        RecurrenceRule recurrenceRule = recurrenceRuleRepository.findById(recurrenceId)
                .orElseThrow(() -> new RecurrenceRuleNotFoundException("Recurrence Rule not found: " + recurrenceId));

        UUID groupId = recurrenceRule.getGroupId();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));

        permissionService.validateCanEdit(groupId, userId);

        scheduled = ScheduledTransaction.builder()
                .id(scheduled.getId())
                .ruleId(scheduled.getRuleId())
                .date(scheduled.getDate())
                .amount(scheduled.getAmount())
                .status(ScheduledStatus.SKIPPED)
                .generatedTransactionId(scheduled.getGeneratedTransactionId())
                .build();

        return scheduledRepository.save(scheduled);
    }
}
