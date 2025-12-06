package monange.budget.application.usecase.paymentMethod;

import  monange.budget.domain.model.PaymentMethod;
import  monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.exception.paymentMethod.PaymentMethodNotFoundException;
import  monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetPaymentMethodByIdUseCase {

    private final PaymentMethodRepository repository;
    private final GroupPermissionService groupPermissionService;

    public GetPaymentMethodByIdUseCase(
            PaymentMethodRepository repository,
            GroupPermissionService groupPermissionService
    ) {
        this.repository = repository;
        this.groupPermissionService = groupPermissionService;
    }

    public PaymentMethod execute(UUID id, UUID userId) {

        PaymentMethod paymentMethod = repository.findById(id)
                .orElseThrow(() -> new PaymentMethodNotFoundException(id));

        groupPermissionService.validateMembership(paymentMethod.getGroupId(), userId);

        return paymentMethod;
    }
}
