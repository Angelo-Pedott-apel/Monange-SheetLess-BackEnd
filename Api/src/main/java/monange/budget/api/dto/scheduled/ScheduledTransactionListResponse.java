package monange.budget.api.dto.scheduled;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledTransactionListResponse {

    private List<ScheduledTransactionResponse> scheduledTransactions;

    public static ScheduledTransactionListResponse fromDomain(List<monange.budget.domain.model.ScheduledTransaction> domainList) {
        return ScheduledTransactionListResponse.builder()
                .scheduledTransactions(domainList.stream()
                        .map(ScheduledTransactionResponse::fromDomain)
                        .toList())
                .build();
    }
}
