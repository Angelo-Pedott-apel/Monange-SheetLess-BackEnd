package monange.budget.api.dto.imports;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CsvImportRowResponse {
    private int rowNumber;
    private String rawLine;
    private UUID categoryId;
    private String categoryName;
    private UUID paymentMethodId;
    private String paymentMethodName;
    private LocalDate date;
    private BigDecimal amount;
    private String currency;
    private String description;
    private boolean valid;
    private boolean duplicate;
    private List<String> errors;
}

