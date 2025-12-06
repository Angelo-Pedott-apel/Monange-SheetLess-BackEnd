package monange.budget.domain.repository;

import monange.budget.domain.model.PaymentMethod;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodRepository {

    PaymentMethod save(PaymentMethod paymentMethod);

    Optional<PaymentMethod> findById(UUID id);

    List<PaymentMethod> findByGroupId(UUID groupId);

    boolean existsByNameAndGroupId(String name, UUID groupId);

    boolean existsByNameAndGroupIdAndIdNot(String name, UUID groupId, UUID id);

    void deleteById(UUID id);

    // TODO: Implement when Transaction entity is ready
    boolean hasTransactions(UUID paymentMethodId);

    Optional<PaymentMethod> findByNameIgnoreCaseAndGroupId(String name, UUID groupId);
}