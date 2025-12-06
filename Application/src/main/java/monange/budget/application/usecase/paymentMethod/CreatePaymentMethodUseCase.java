package monange.budget.application.usecase.paymentMethod;

import monange.budget.domain.exception.paymentMethod.DuplicatePaymentMethodNameException;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.model.PaymentMethodType;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class CreatePaymentMethodUseCase {

    private final PaymentMethodRepository paymentMethodRepository;
    private final GroupPermissionService groupPermissionService;

    public CreatePaymentMethodUseCase(PaymentMethodRepository paymentMethodRepository,
                                      GroupPermissionService groupPermissionService) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.groupPermissionService = groupPermissionService;
    }

    @Transactional
    public PaymentMethod execute(UUID groupId,
                                 PaymentMethodType type,
                                 String name,
                                 String currency,
                                 Integer closingDay,
                                 Integer dueDay,
                                 UUID ownerUserId) {

        // Validate group membership
        groupPermissionService.validateMembership(groupId, ownerUserId);

        // Validate duplicate name inside the group
        if (paymentMethodRepository.existsByNameAndGroupId(name, groupId)) {
            throw new DuplicatePaymentMethodNameException(name, groupId);
        }

        // Build domain model
        PaymentMethod paymentMethod = PaymentMethod.builder()
                .groupId(groupId)
                .ownerUserId(ownerUserId)
                .type(type)
                .name(name)
                .currency(currency)
                .closingDay(closingDay)
                .dueDay(dueDay)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Domain validation
        paymentMethod.validate();

        // Persist
        return paymentMethodRepository.save(paymentMethod);
    }
}
