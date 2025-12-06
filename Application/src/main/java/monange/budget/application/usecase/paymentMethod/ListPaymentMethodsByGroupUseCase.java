package monange.budget.application.usecase.paymentMethod;

import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListPaymentMethodsByGroupUseCase {

    private final PaymentMethodRepository repository;
    private final GroupPermissionService groupPermissionService;

    public ListPaymentMethodsByGroupUseCase(
            PaymentMethodRepository repository,
            GroupPermissionService groupPermissionService
    ) {
        this.repository = repository;
        this.groupPermissionService = groupPermissionService;
    }

    public List<PaymentMethod> execute(UUID groupId, UUID userId) {
        groupPermissionService.validateMembership(groupId, userId);

        return repository.findByGroupId(groupId);
    }
}
