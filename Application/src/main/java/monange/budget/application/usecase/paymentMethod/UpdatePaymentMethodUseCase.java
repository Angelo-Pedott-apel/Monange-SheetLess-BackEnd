package monange.budget.application.usecase.paymentMethod;

import monange.budget.domain.exception.paymentMethod.PaymentMethodNotFoundException;
import monange.budget.domain.exception.paymentMethod.InvalidPaymentMethodOperationException;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.model.PaymentMethodType;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UpdatePaymentMethodUseCase {

    private final PaymentMethodRepository repository;
    private final GroupPermissionService permissionService;

    public UpdatePaymentMethodUseCase(PaymentMethodRepository repository,
                                      GroupPermissionService permissionService) {
        this.repository = repository;
        this.permissionService = permissionService;
    }

    @Transactional
    public PaymentMethod execute(
            UUID paymentMethodId,
            UUID requestingUserId,
            PaymentMethodType newType,
            String newName,
            String newCurrency,
            Integer newClosingDay,
            Integer newDueDay
    ) {
        // Fetch existing method
        PaymentMethod existing = repository.findById(paymentMethodId)
                .orElseThrow(() -> new PaymentMethodNotFoundException(paymentMethodId));

        // Permission: must be able to edit the group
        permissionService.validateCanEdit(existing.getGroupId(), requestingUserId);

        // Validate uniqueness of name inside group
        if (repository.existsByNameAndGroupIdAndIdNot(
                newName,
                existing.getGroupId(),
                existing.getId()
        )) {
            throw new InvalidPaymentMethodOperationException(
                    "A payment method with this name already exists in this group"
            );
        }

        // Domain rules (example: credit card requires closing/due day)
        if (newType == PaymentMethodType.CREDIT_CARD) {
            if (newClosingDay == null || newDueDay == null) {
                throw new InvalidPaymentMethodOperationException(
                        "Closing day and due day are required for credit card payment methods"
                );
            }
        }

        // Build new immutable domain object
        PaymentMethod updated = PaymentMethod.builder()
                .id(existing.getId())
                .groupId(existing.getGroupId())
                .ownerUserId(existing.getOwnerUserId())
                .type(newType)
                .name(newName)
                .currency(newCurrency)
                .closingDay(newClosingDay)
                .dueDay(newDueDay)
                .createdAt(existing.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        return repository.save(updated);
    }
}
