package monange.budget.api.dto.user;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for user information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String name;
    private String email;
    private Instant createdAt;
    private Instant updatedAt;

    public static class TransactionRequest {
    }

    /**
     * Request DTO for updating an existing transaction
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateTransactionRequest {

        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "Amount must have maximum 2 decimal places")
        private BigDecimal amount;

        private LocalDate date;

        private UUID categoryId;

        private UUID paymentMethodId;

        @Size(min = 3, max = 3, message = "Currency must be exactly 3 characters")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be 3 uppercase letters")
        private String currency;

        @Pattern(regexp = "^(EXPENSE|INCOME)$", message = "Type must be EXPENSE or INCOME")
        private String type;

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        private String description;
    }
}
