package monange.budget.application.usecase.dashboard;

import lombok.Getter;
import monange.budget.domain.model.CategoryAggregation;
import monange.budget.domain.model.TrendPoint;
import monange.budget.domain.repository.TransactionAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetDashboardUseCase {

    private final TransactionAnalyticsRepository analyticsRepository;
    private final int TOP_N = 10;

    @Transactional(readOnly = true)
    public DashboardResult execute(UUID groupId, LocalDate from, LocalDate to) {
        // Balance for the current month (from/to provided)
        BigDecimal balance = analyticsRepository.computeBalance(groupId, from, to);

        // YTD: compute separately - caller may pass from=start-of-year
        // Top categories
        List<CategoryAggregation> topCategories = analyticsRepository.aggregateByCategory(groupId, from, to, TOP_N);

        // Monthly trend last 12 months if range matches; otherwise compute for provided range
        LocalDate trendFrom = from;
        LocalDate trendTo = to;
        List<TrendPoint> trends = analyticsRepository.aggregateTrends(groupId, trendFrom, trendTo, "monthly");

        return new DashboardResult(balance, topCategories, trends);
    }

    @Getter
    public static class DashboardResult {
        private final BigDecimal balance;
        private final List<CategoryAggregation> topCategories;
        private final List<TrendPoint> trends;

        public DashboardResult(BigDecimal balance, List<CategoryAggregation> topCategories, List<TrendPoint> trends) {
            this.balance = balance;
            this.topCategories = topCategories;
            this.trends = trends;
        }

    }
}

