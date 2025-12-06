package monange.budget.application.usecase.transaction;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.model.TransactionStatus;
import monange.budget.domain.model.TransactionType;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateTransactionUseCase {

    private final TransactionRepository repository;

    @Transactional
    public Transaction execute(
            UUID groupId,
            UUID paymentMethodId,
            UUID createdBy,
            UUID categoryId,
            BigDecimal amount,
            String currency,
            LocalDate date,
            TransactionType type,
            TransactionStatus status,
            String description,
            Integer installmentNumber,
            Integer installmentTotal,
            UUID parentTransactionId
    ) {
        // Simple mandatory validation
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero");

        if (currency == null || currency.length() != 3)
            throw new IllegalArgumentException("Currency must be 3 letters");

        if (date == null)
            throw new IllegalArgumentException("Date is required");

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .groupId(groupId)
                .paymentMethodId(paymentMethodId)
                .createdBy(createdBy)
                .categoryId(categoryId)
                .amount(amount)
                .currency(currency.toUpperCase())
                .date(date)
                .type(type)
                .status(status)
                .description(description)
                .installmentNumber(installmentNumber)
                .installmentTotal(installmentTotal)
                .parentTransactionId(parentTransactionId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return repository.save(transaction);
    }
}
