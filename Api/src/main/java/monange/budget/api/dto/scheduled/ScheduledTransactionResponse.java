package monange.budget.api.dto.scheduled;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledTransactionResponse {

    private UUID id;
    private UUID ruleId;
    private LocalDate date;
    private BigDecimal amount;
    private String status;
    private UUID generatedTransactionId;

    public static ScheduledTransactionResponse fromDomain(monange.budget.domain.model.ScheduledTransaction domain) {
        return ScheduledTransactionResponse.builder()
                .id(domain.getId())
                .ruleId(domain.getRuleId())
                .date(domain.getDate())
                .amount(domain.getAmount())
                .status(domain.getStatus().name())
                .generatedTransactionId(domain.getGeneratedTransactionId())
                .build();
    }
}

