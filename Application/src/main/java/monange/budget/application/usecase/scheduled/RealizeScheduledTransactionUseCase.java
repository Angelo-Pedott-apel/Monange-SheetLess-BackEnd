package monange.budget.application.usecase.scheduled;

import lombok.RequiredArgsConstructor;
import monange.budget.application.usecase.transaction.CreateTransactionUseCase;
import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.exception.paymentMethod.PaymentMethodNotFoundException;
import monange.budget.domain.exception.recurrence.RecurrenceRuleNotFoundException;
import monange.budget.domain.model.*;
import monange.budget.domain.repository.*;
import monange.budget.domain.service.GroupPermissionService;
import monange.budget.domain.exception.scheduled.ScheduledTransactionNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RealizeScheduledTransactionUseCase {

    private final ScheduledTransactionRepository scheduledRepository;
    private final RecurrenceRuleRepository recurrenceRuleRepository;
    private final GroupRepository groupRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final CreateTransactionUseCase createTransactionUseCase;
    private final GroupPermissionService permissionService;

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

        UUID paymentmethodId = recurrenceRule.getPaymentMethodId();

        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentmethodId)
                        .orElseThrow(() -> new PaymentMethodNotFoundException(paymentmethodId));


        permissionService.validateCanEdit(groupId, userId);

        if (scheduled.getStatus() != ScheduledStatus.PENDING)
            throw new IllegalStateException("Only PENDING transactions can be realized");



        // Call existing CreateTransactionUseCase
        Transaction created =  createTransactionUseCase.execute(
                recurrenceRule.getGroupId(),
                recurrenceRule.getPaymentMethodId(),
                userId,
                recurrenceRule.getCategoryId(),
                scheduled.getAmount(),
                recurrenceRule.getCurrency(),
                scheduled.getDate(),
                TransactionType.INCOME, // type
                TransactionStatus.SCHEDULED, // status
                null, // TODO: get the category? recurrence?
                null,
                null,
                null
        );

        scheduled = ScheduledTransaction.builder()
                .id(scheduled.getId())
                .ruleId(scheduled.getRuleId())
                .date(scheduled.getDate())
                .amount(scheduled.getAmount())
                .status(ScheduledStatus.GENERATED)
                .generatedTransactionId(created.getId()) // TODO: return real Transaction ID
                .build();

        return scheduledRepository.save(scheduled);
    }
}
