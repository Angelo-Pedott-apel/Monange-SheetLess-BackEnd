package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.CategoryAggregation;
import monange.budget.domain.model.PaymentMethodAggregation;
import monange.budget.domain.model.TrendPoint;
import monange.budget.domain.repository.TransactionAnalyticsRepository;
import monange.budget.infrastructure.persistence.jpa.JpaTransactionAnalyticsSpringRepository;
import monange.budget.infrastructure.repository.projection.CategoryAggProjection;
import monange.budget.infrastructure.repository.projection.PaymentMethodAggProjection;
import monange.budget.infrastructure.repository.projection.TrendAggProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TransactionAnalyticsRepositoryAdapter implements TransactionAnalyticsRepository {

    private final JpaTransactionAnalyticsSpringRepository springRepo;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "analytics:byCategory", key = "T(java.util.Objects).hash(#groupId, #from, #to, #limit, #type)")
    public List<CategoryAggregation> aggregateByCategory(UUID groupId, LocalDate from, LocalDate to, int limit) {
        List<CategoryAggProjection> rows = springRepo.aggregateByCategory(groupId, from, to, null, limit);
        return rows.stream()
                .map(r -> new CategoryAggregation(r.getCategoryId(), null, r.getTotal(), r.getCount()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "analytics:byPaymentMethod", key = "T(java.util.Objects).hash(#groupId, #from, #to, #limit, #type)")
    public List<PaymentMethodAggregation> aggregateByPaymentMethod(UUID groupId, LocalDate from, LocalDate to, int limit) {
        List<PaymentMethodAggProjection> rows = springRepo.aggregateByPaymentMethod(groupId, from, to, null, limit);
        return rows.stream()
                .map(r -> new PaymentMethodAggregation(r.getPaymentMethodId(), null, r.getTotal(), r.getCount()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "analytics:trends", key = "T(java.util.Objects).hash(#groupId, #from, #to, #granularity)")
    public List<TrendPoint> aggregateTrends(UUID groupId, LocalDate from, LocalDate to, String granularity) {
        String period = switch (granularity.toLowerCase()) {
            case "daily" -> "day";
            case "weekly" -> "week";
            default -> "month";
        };
        List<TrendAggProjection> rows = springRepo.aggregateTrends(groupId, from, to, period);
        return rows.stream().map(r -> new TrendPoint(r.getPeriod(), r.getIncome(), r.getExpense())).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "analytics:balance", key = "T(java.util.Objects).hash(#groupId, #from, #to)")
    public BigDecimal computeBalance(UUID groupId, LocalDate from, LocalDate to) {
        BigDecimal result = springRepo.computeBalance(groupId, from, to);
        return result == null ? BigDecimal.ZERO : result;
    }
}

