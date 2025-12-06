package monange.budget.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Pure domain model for a Transaction.
 * Contains only business-state, no persistence annotations.
 */
@Value
@Builder(toBuilder = true)
public class Transaction {

    UUID id;
    UUID groupId;
    UUID paymentMethodId;
    UUID createdBy;
    UUID categoryId;

    BigDecimal amount;
    String currency;
    LocalDate date;

    TransactionType type;
    TransactionStatus status;

    String description;

    // Installment fields
    Integer installmentNumber;
    Integer installmentTotal;
    UUID parentTransactionId;

    Instant createdAt;
    Instant updatedAt;

    public boolean isRealized() {
        return false;
    }

    public void validate() {
    }
}
