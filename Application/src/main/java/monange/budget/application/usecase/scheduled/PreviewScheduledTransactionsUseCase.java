package monange.budget.application.usecase.scheduled;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.*;
import monange.budget.domain.repository.ScheduledTransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.application.util.ScheduleUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PreviewScheduledTransactionsUseCase {

    private final ScheduledTransactionRepository scheduledRepository;
    private final GroupPermissionService permissionService;

    private static final int PREVIEW_MONTHS = 12;

    public List<ScheduledTransaction> execute(RecurrenceRule rule, UUID userId) {
        // Membership check
        permissionService.validateMembership(rule.getGroupId(), userId);

        List<ScheduledTransaction> preview = new ArrayList<>();
        LocalDate current = rule.getStartDate();
        LocalDate end = rule.getEndDate() != null ?
                rule.getEndDate() : current.plusMonths(PREVIEW_MONTHS);

        while (!current.isAfter(end) && preview.size() < PREVIEW_MONTHS * 5) { // safeguard
            LocalDate occurrence = current;
            switch (rule.getInterval()) {
                case DAILY -> occurrence = current;
                case WEEKLY -> occurrence = current;
                case MONTHLY -> occurrence = ScheduleUtils.adjustDayOfMonth(current, rule.getDayOfMonth());
                case YEARLY -> occurrence = LocalDate.of(current.getYear(), current.getMonth(), rule.getDayOfMonth() != null ? rule.getDayOfMonth() : current.getDayOfMonth());
            }

            occurrence = ScheduleUtils.adjustBusinessDay(occurrence);

            if (!occurrence.isBefore(LocalDate.now()) && !scheduledRepository.existsByRuleIdAndDate(rule.getId(), occurrence)) {
                preview.add(ScheduledTransaction.builder()
                        .id(UUID.randomUUID())
                        .ruleId(rule.getId())
                        .date(occurrence)
                        .amount(rule.getAmount())
                        .status(ScheduledStatus.PENDING)
                        .build());
            }

            current = switch (rule.getInterval()) {
                case DAILY -> current.plusDays(1);
                case WEEKLY -> current.plusWeeks(1);
                case MONTHLY -> current.plusMonths(1);
                case YEARLY -> current.plusYears(1);
            };
        }

        return preview;
    }
}
