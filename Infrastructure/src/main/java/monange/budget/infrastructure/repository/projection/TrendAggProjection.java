package monange.budget.infrastructure.repository.projection;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface TrendAggProjection {
    LocalDate getPeriod();
    BigDecimal getIncome();
    BigDecimal getExpense();
}
