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
 * Scheduled transaction entity
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScheduledTransaction {
    private UUID id;
    private UUID ruleId;
    private LocalDate date;
    private BigDecimal amount;
    private ScheduledStatus status;
    private UUID generatedTransactionId;
    private Instant createdAt;
}
