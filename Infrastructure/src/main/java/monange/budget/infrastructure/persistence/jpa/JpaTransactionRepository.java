package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface JpaTransactionRepository extends JpaRepository<TransactionEntity, UUID> {

    // Basic filters
    List<TransactionEntity> findByGroupId(UUID groupId);

    List<TransactionEntity> findByPaymentMethodId(UUID paymentMethodId);

    List<TransactionEntity> findByCategoryId(UUID categoryId);

    List<TransactionEntity> findByCreatedBy(UUID createdBy);

    // Date filters
    List<TransactionEntity> findByDate(LocalDate date);

    List<TransactionEntity> findByDateBetween(LocalDate start, LocalDate end);


    // Installment relationships
    List<TransactionEntity> findByParentTransactionId(UUID parentTransactionId);

    // Combined filters
    List<TransactionEntity> findByGroupIdAndDateBetween(UUID groupId, LocalDate start, LocalDate end);

    List<TransactionEntity> findByGroupIdAndCategoryId(UUID groupId, UUID categoryId);

    List<TransactionEntity> findByParentTransactionIdAndDateGreaterThanEqual(UUID parentId, LocalDate date);

    List<TransactionEntity> findByPaymentMethodIdAndDateBetween(UUID paymentMethodId, LocalDate start, LocalDate end);

}

