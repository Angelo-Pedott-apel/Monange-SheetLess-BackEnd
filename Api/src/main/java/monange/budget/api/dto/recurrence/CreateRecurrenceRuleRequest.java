package monange.budget.api.dto.recurrence;

import jakarta.validation.constraints.*;
import lombok.*;
import monange.budget.domain.model.RecurrenceInterval;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRecurrenceRuleRequest {

    @NotNull
    private UUID groupId;

    @NotNull
    private UUID categoryId;

    @NotNull
    private UUID paymentMethodId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;

    @NotNull
    private RecurrenceInterval interval; // DAILY, WEEKLY, MONTHLY, YEARLY

    private Integer dayOfMonth;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean active = true;
}

