package monange.budget.application.usecase.dashboard;

import monange.budget.domain.model.PaymentMethodAggregation;
import monange.budget.domain.repository.TransactionAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetAnalyticsByPaymentMethodUseCase {
    private final TransactionAnalyticsRepository analyticsRepository;

    @Transactional(readOnly = true)
    public List<PaymentMethodAggregation> execute(UUID groupId, LocalDate from, LocalDate to, int limit) {
        return analyticsRepository.aggregateByPaymentMethod(groupId, from, to, limit);
    }
}

