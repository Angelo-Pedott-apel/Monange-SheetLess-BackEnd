package monange.budget.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.infrastructure.persistence.entity.TransactionEntity;
import monange.budget.infrastructure.persistence.mapper.TransactionMapper;
import monange.budget.infrastructure.persistence.jpa.JpaTransactionRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final JpaTransactionRepository jpaRepository;
    private final TransactionMapper mapper;

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = mapper.toEntity(transaction);
        TransactionEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Transaction> findByGroupId(UUID groupId) {
        return mapper.toDomainList(jpaRepository.findByGroupId(groupId));
    }

    @Override
    public List<Transaction> findByDate(LocalDate date) {
        return mapper.toDomainList(jpaRepository.findByDate(date));
    }


    @Override
    public List<Transaction> saveAll(List<Transaction> transactions) {
        return transactions.stream()
                .map(mapper::toEntity)
                .map(jpaRepository::save)
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findByGroupIdAndDateBetween(
            UUID groupId, LocalDate startDate, LocalDate endDate) {
        return jpaRepository
                .findByGroupIdAndDateBetween(groupId, startDate, endDate)   // returns entities
                .stream()
                .map(mapper::toDomain)                                      // convert to domain
                .toList();
    }

    @Override
    public List<Transaction> findByParentTransactionId(UUID parentId) {
        return jpaRepository.findByParentTransactionId(parentId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findInstallmentsByParentId(UUID parentId) {
        return null;
    }


    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteAll(List<Transaction> transactions) {
        var entities = mapper.toEntityList(transactions);
        jpaRepository.deleteAll(entities);
    }

    @Override
    public boolean existsById(UUID id) {
        return false;
    }

    @Override
    public long countByGroupId(UUID groupId) {
        return 0;
    }

    @Override
    public List<Transaction> findByParentTransactionIdAndDateGreaterThanEqual(UUID parentId, LocalDate date) {
        return jpaRepository.findByParentTransactionIdAndDateGreaterThanEqual(parentId, date).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByDateAmountCategoryDescription(UUID groupId, LocalDate date, BigDecimal amount, UUID categoryId, String description) {
        // TODO: Implement
        return false;
    }

    @Override
    public List<Transaction> findByCategory(UUID categoryId) {
        return jpaRepository.findByCategoryId(categoryId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Transaction> findByPaymentMethodAndDateBetween(UUID paymentMethodId, LocalDate start, LocalDate end) {
        return jpaRepository.findByPaymentMethodIdAndDateBetween(paymentMethodId, start, end).stream().map(mapper::toDomain).toList();
    }

    @Override
    public  List<Transaction> findByPaymentMethod(UUID paymentMethoId){
        return jpaRepository.findByPaymentMethodId(paymentMethoId).stream().map(mapper::toDomain).toList();
    }
}
