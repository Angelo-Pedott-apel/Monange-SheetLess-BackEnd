package monange.budget.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Payment method entity
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class PaymentMethod {
    private UUID id;
    private UUID groupId;
    private UUID ownerUserId;
    private PaymentMethodType type;
    private String name;
    private String currency;
    private Integer closingDay;  // For credit cards
    private Integer dueDay;      // For credit cards
    private Instant createdAt;
    private Instant updatedAt;

    public boolean isCreditCard() {
        return type == PaymentMethodType.CREDIT_CARD;
    }

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Payment method name is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Payment method type is required");
        }
        if (groupId == null) {
            throw new IllegalArgumentException("Group ID is required");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }

        // Credit card specific validation
        if (isCreditCard()) {
            if (closingDay == null || closingDay < 1 || closingDay > 31) {
                throw new IllegalArgumentException(
                        "Credit card closing day must be between 1 and 31");
            }
            if (dueDay == null || dueDay < 1 || dueDay > 31) {
                throw new IllegalArgumentException(
                        "Credit card due day must be between 1 and 31");
            }
        }
    }
}
