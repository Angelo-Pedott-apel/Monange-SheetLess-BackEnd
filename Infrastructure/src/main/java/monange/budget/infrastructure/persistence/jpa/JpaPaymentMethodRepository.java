package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaPaymentMethodRepository extends JpaRepository<PaymentMethodEntity, UUID> {

    List<PaymentMethodEntity> findByGroupId(UUID groupId);

    boolean existsByNameAndGroupId(String name, UUID groupId);

    boolean existsByNameAndGroupIdAndIdNot(String name, UUID groupId, UUID id);

    Optional<PaymentMethodEntity> findByNameIgnoreCaseAndGroupId(String name, UUID groupId);
}
