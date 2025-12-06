package monange.budget.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.infrastructure.persistence.entity.PaymentMethodEntity;
import monange.budget.infrastructure.persistence.jpa.JpaPaymentMethodRepository;
import monange.budget.infrastructure.persistence.mapper.PaymentMethodMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PaymentMethodRepositoryAdapter implements PaymentMethodRepository {

    private final JpaPaymentMethodRepository jpaRepository;
    private final PaymentMethodMapper mapper;

    @Override
    public PaymentMethod save(PaymentMethod paymentMethod) {
        PaymentMethodEntity entity = mapper.toEntity(paymentMethod);
        PaymentMethodEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<PaymentMethod> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<PaymentMethod> findByGroupId(UUID groupId) {
        return jpaRepository.findByGroupId(groupId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByNameAndGroupId(String name, UUID groupId) {
        return jpaRepository.existsByNameAndGroupId(name, groupId);
    }

    @Override
    public boolean existsByNameAndGroupIdAndIdNot(String name, UUID groupId, UUID id) {
        return jpaRepository.existsByNameAndGroupIdAndIdNot(name, groupId, id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean hasTransactions(UUID paymentMethodId) {
        // TODO: Implement when Transaction entity is ready
        return false;
    }

    @Override
    public Optional<PaymentMethod> findByNameIgnoreCaseAndGroupId(String name, UUID groupId) {
        return jpaRepository.findByNameIgnoreCaseAndGroupId(name, groupId).map(mapper::toDomain);
    }
}