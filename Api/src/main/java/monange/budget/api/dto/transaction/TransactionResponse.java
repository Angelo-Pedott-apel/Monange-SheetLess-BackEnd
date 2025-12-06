package monange.budget.api.dto.transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for transaction data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private UUID id;
    private UUID groupId;
    private UUID categoryId;
    private UUID paymentMethodId;
    private UUID createdBy;

    private BigDecimal amount;
    private String currency;
    private LocalDate date;

    private String type;  // EXPENSE or INCOME
    private String status;  // REALIZED or SCHEDULED

    private String description;

    // Installment info
    private Integer installmentNumber;
    private Integer installmentTotal;
    private UUID parentTransactionId;

    private Instant createdAt;
    private Instant updatedAt;

    // Computed fields (optional, can be useful for frontend)
    public boolean isInstallment() {
        return installmentNumber != null && installmentTotal != null;
    }
}