package monange.budget.api.dto.recurrence;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecurrenceRuleResponse {

    private UUID id;
    private UUID groupId;
    private UUID createdBy;
    private UUID categoryId;
    private UUID paymentMethodId;
    private BigDecimal amount;
    private String currency;
    private String interval;
    private Integer dayOfMonth;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;
    private java.time.Instant createdAt;

    public static RecurrenceRuleResponse fromDomain(monange.budget.domain.model.RecurrenceRule domain) {
        return RecurrenceRuleResponse.builder()
                .id(domain.getId())
                .groupId(domain.getGroupId())
                .createdBy(domain.getCreatedBy())
                .categoryId(domain.getCategoryId())
                .paymentMethodId(domain.getPaymentMethodId())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .interval(domain.getInterval().name())
                .dayOfMonth(domain.getDayOfMonth())
                .startDate(domain.getStartDate())
                .endDate(domain.getEndDate())
                .active(domain.isActive())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
