package monange.budget.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ResolvedImportRow {
    private ParsedCsvRow parsed;
    private UUID categoryId;
    private UUID paymentMethodId;
}
