package monange.budget.infrastructure.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentMethodAggProjection {
    UUID getPaymentMethodId();
    BigDecimal getTotal();
    long getCount();
}

