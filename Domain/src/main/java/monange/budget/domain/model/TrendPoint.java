package monange.budget.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrendPoint {
    private LocalDate period; // represent start of period (e.g., first day of month)
    private BigDecimal income;
    private BigDecimal expense;
}

