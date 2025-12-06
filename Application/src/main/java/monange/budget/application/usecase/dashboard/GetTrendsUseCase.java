package monange.budget.application.usecase.dashboard;

import monange.budget.domain.model.TrendPoint;
import monange.budget.domain.repository.TransactionAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetTrendsUseCase {
    private final TransactionAnalyticsRepository analyticsRepository;

    @Transactional(readOnly = true)
    public List<TrendPoint> execute(UUID groupId, LocalDate from, LocalDate to, String granularity) {
        return analyticsRepository.aggregateTrends(groupId, from, to, granularity);
    }
}
