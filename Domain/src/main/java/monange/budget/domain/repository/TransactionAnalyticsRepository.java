package monange.budget.domain.repository;

import monange.budget.domain.model.CategoryAggregation;
import monange.budget.domain.model.PaymentMethodAggregation;
import monange.budget.domain.model.TrendPoint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionAnalyticsRepository {
    List<CategoryAggregation> aggregateByCategory(UUID groupId, LocalDate from, LocalDate to, int limit);
    List<PaymentMethodAggregation> aggregateByPaymentMethod(UUID groupId, LocalDate from, LocalDate to, int limit);
    List<TrendPoint> aggregateTrends(UUID groupId, LocalDate from, LocalDate to, String granularity); // granularity: daily/weekly/monthly
    // convenience shortcuts
    BigDecimal computeBalance(UUID groupId, LocalDate from, LocalDate to); // income - expense within range
}
