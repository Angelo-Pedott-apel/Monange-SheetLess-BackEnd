package monange.budget.application.usecase.transaction;

import monange.budget.domain.exception.transaction.TransactionNotFoundException;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.domain.service.TransactionPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class UpdateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionPermissionService permissionService;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository,
                                    TransactionPermissionService permissionService) {
        this.transactionRepository = transactionRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public Transaction execute(
            UUID transactionId,
            UUID userId,
            BigDecimal amount,
            LocalDate date,
            String currency,
            UUID categoryId,
            UUID paymentMethodId,
            String description
    ) {
        // --- 1. Load current transaction ---
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        // --- 2. Permission check ---
        permissionService.validateCanEdit(tx, userId);

        // --- 3. Build updated transaction using toBuilder ---
        Transaction updated = tx.toBuilder()
                .amount(amount != null ? amount : tx.getAmount())
                .date(date != null ? date : tx.getDate())
                .currency(currency != null ? currency.toUpperCase() : tx.getCurrency())
                .categoryId(categoryId != null ? categoryId : tx.getCategoryId())
                .paymentMethodId(paymentMethodId != null ? paymentMethodId : tx.getPaymentMethodId())
                .description(description != null ? description : tx.getDescription())
                .updatedAt(Instant.now())
                .build();

        // --- 4. Save updated domain model ---
        return transactionRepository.save(updated);
    }
}
