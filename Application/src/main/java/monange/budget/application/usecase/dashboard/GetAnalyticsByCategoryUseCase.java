package monange.budget.application.usecase.dashboard;

import monange.budget.domain.model.CategoryAggregation;
import monange.budget.domain.repository.TransactionAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetAnalyticsByCategoryUseCase {
    private final TransactionAnalyticsRepository analyticsRepository;

    @Transactional(readOnly = true)
    public List<CategoryAggregation> execute(UUID groupId, LocalDate from, LocalDate to, int limit) {
        return analyticsRepository.aggregateByCategory(groupId, from, to, limit);
    }
}

