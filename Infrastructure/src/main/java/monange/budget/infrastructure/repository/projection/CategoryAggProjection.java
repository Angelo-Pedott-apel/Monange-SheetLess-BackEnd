package monange.budget.infrastructure.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface CategoryAggProjection {
    UUID getCategoryId();
    BigDecimal getTotal();
    long getCount();
}

