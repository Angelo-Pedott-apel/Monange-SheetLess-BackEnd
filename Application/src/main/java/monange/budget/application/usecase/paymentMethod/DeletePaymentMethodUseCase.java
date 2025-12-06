package monange.budget.application.usecase.paymentMethod;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.exception.InsufficientPermissionException;
import monange.budget.domain.exception.paymentMethod.PaymentMethodHasTransactionsException;
import monange.budget.domain.exception.paymentMethod.PaymentMethodNotFoundException;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeletePaymentMethodUseCase {

    private final PaymentMethodRepository paymentMethodRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional
    public void execute(UUID paymentMethodId, UUID userId) {

        log.debug("Deleting payment method with id: {}", paymentMethodId);

        // Fetch existing payment method
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                .orElseThrow(() -> new PaymentMethodNotFoundException(paymentMethodId));

        // Validate group membership
        groupPermissionService.validateMembership(paymentMethod.getGroupId(), userId);

        // Only owner can delete
        if (!paymentMethod.getOwnerUserId().equals(userId)) {
            throw new InsufficientPermissionException("Only the owner can delete this payment method");
        }

        // Check for existing transactions
        // TODO: Implement when Transaction entity is ready
        if (paymentMethodRepository.hasTransactions(paymentMethodId)) {
            throw new PaymentMethodHasTransactionsException(paymentMethodId);
        }

        // Delete
        paymentMethodRepository.deleteById(paymentMethodId);

        log.info("Payment method deleted with id: {}", paymentMethodId);
    }
}