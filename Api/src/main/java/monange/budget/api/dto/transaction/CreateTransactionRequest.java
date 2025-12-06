package monange.budget.api.dto.transaction;

import jakarta.validation.constraints.*;
import lombok.Data;
import monange.budget.domain.model.TransactionStatus;
import monange.budget.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateTransactionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Category is required")
    private UUID categoryId;

    @NotNull(message = "Payment method is required")
    private UUID paymentMethodId;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String currency;

    @NotNull(message = "Type is required")
    private TransactionType type;  // EXPENSE or INCOME

    @NotNull(message = "Type is required")
    private TransactionStatus status; // REALIZED or SCHEDULED

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @Min(value = 1, message = "Installment must be at least 1")
    @Max(value = 120, message = "bigger than the max")
    private Integer installmentNumber;

    @Min(value = 2, message = "Installments must be at least 2")
    @Max(value = 120, message = "Maximum 120 installments allowed")
    private Integer installmentTotal;


    private UUID parentTransactionId;
}