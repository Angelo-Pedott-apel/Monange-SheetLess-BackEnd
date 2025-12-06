package monange.budget.application.usecase.scheduled;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.domain.model.ScheduledStatus;
import monange.budget.domain.model.ScheduledTransaction;
import monange.budget.domain.repository.ScheduledTransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.application.util.ScheduleUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenerateScheduledTransactionsUseCase {

    private final ScheduledTransactionRepository scheduledRepository;
    private final GroupPermissionService permissionService;

    private static final int GENERATE_MONTHS = 12;

    @Transactional
    public List<ScheduledTransaction> execute(RecurrenceRule rule, UUID userId) {
        permissionService.validateCanEdit(rule.getGroupId(), userId);

        List<ScheduledTransaction> generated = new ArrayList<>();
        LocalDate current = LocalDate.now().isAfter(rule.getStartDate()) ? LocalDate.now() : rule.getStartDate();
        LocalDate end = rule.getEndDate() != null ?
                rule.getEndDate() : current.plusMonths(GENERATE_MONTHS);

        while (!current.isAfter(end)) {
            LocalDate occurrence = switch (rule.getInterval()) {
                case DAILY -> current;
                case WEEKLY -> current;
                case MONTHLY -> ScheduleUtils.adjustDayOfMonth(current, rule.getDayOfMonth());
                case YEARLY -> LocalDate.of(current.getYear(), rule.getStartDate().getMonth(), rule.getDayOfMonth() != null ? rule.getDayOfMonth() : current.getDayOfMonth());
            };

            occurrence = ScheduleUtils.adjustBusinessDay(occurrence);

            if (!scheduledRepository.existsByRuleIdAndDate(rule.getId(), occurrence)) {
                ScheduledTransaction scheduled = ScheduledTransaction.builder()
                        .id(UUID.randomUUID())
                        .ruleId(rule.getId())
                        .date(occurrence)
                        .amount(rule.getAmount())
                        .status(ScheduledStatus.PENDING)
                        .build();
                generated.add(scheduledRepository.save(scheduled));
            }

            current = switch (rule.getInterval()) {
                case DAILY -> current.plusDays(1);
                case WEEKLY -> current.plusWeeks(1);
                case MONTHLY -> current.plusMonths(1);
                case YEARLY -> current.plusYears(1);
            };
        }

        return generated;
    }
}
