package monange.budget.domain.repository;

import monange.budget.domain.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Transaction entity.
 * This is a PORT in hexagonal architecture - implementations are in infrastructure layer.
 */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    List<Transaction> saveAll(List<Transaction> transactions);

    Optional<Transaction> findById(UUID id);

    List<Transaction> findByGroupId(UUID groupId);

    List<Transaction> findByGroupIdAndDateBetween(
            UUID groupId, LocalDate startDate, LocalDate endDate);

    List<Transaction> findByDate(LocalDate date);

    List<Transaction> findByParentTransactionId(UUID parentId);

    List<Transaction> findInstallmentsByParentId(UUID parentId);

    void deleteById(UUID id);

    void deleteAll(List<Transaction> transactions);

    boolean existsById(UUID id);

    long countByGroupId(UUID groupId);

    List<Transaction> findByParentTransactionIdAndDateGreaterThanEqual(UUID parentId, LocalDate date);

    boolean existsByDateAmountCategoryDescription(
            UUID groupId, LocalDate date, BigDecimal amount, UUID categoryId, String description);

    List<Transaction> findByCategory(UUID categoryId);

    List<Transaction> findByPaymentMethodAndDateBetween(UUID paymentMethodId, LocalDate start, LocalDate end);

    List<Transaction> findByPaymentMethod(UUID paymentMethodId);
}

