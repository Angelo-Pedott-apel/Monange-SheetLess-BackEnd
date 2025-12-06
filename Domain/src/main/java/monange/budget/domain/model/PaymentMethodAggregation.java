package monange.budget.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentMethodAggregation {
    private UUID paymentMethodId;
    private String paymentMethodName;
    private BigDecimal total;
    private long count;
}
