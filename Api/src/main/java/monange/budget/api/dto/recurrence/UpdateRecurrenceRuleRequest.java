package monange.budget.api.dto.recurrence;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecurrenceRuleRequest {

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
    private String interval;

    private Integer dayOfMonth;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean active = true;
}
