package monange.budget.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Recurrence rule entity
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecurrenceRule {
    private UUID id;
    private UUID groupId;
    private UUID createdBy;
    private UUID categoryId;
    private UUID paymentMethodId;
    private BigDecimal amount;
    private String currency;
    private RecurrenceInterval interval;
    private Integer dayOfMonth;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;
    private Instant createdAt;

    public void validate() {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (interval == null) {
            throw new IllegalArgumentException("Interval is required");
        }
        if (interval == RecurrenceInterval.MONTHLY &&
                (dayOfMonth == null || dayOfMonth < 1 || dayOfMonth > 31)) {
            throw new IllegalArgumentException(
                    "Day of month must be between 1 and 31 for monthly recurrence");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required");
        }
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }
}
