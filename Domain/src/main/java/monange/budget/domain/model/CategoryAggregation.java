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
public class CategoryAggregation {
    private UUID categoryId;
    private String categoryName; // optional, can be resolved by joining category repo
    private BigDecimal total;
    private long count;
}
