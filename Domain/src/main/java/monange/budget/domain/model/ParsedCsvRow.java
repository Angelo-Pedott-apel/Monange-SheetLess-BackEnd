package monange.budget.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class ParsedCsvRow {
    private int rowNumber;
    private String rawLine;

    private LocalDate date;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String categoryName;
    private String paymentMethodName;
    private TransactionType type;     // EXPENSE / INCOME / TRANSFER
    private TransactionStatus status; // REALIZED / PLANNED
    private Integer installmentNumber;
    private Integer installmentTotal;

    private List<String> errors;
    private boolean duplicate;

    public boolean isValid() {
        return errors == null || errors.isEmpty();
    }
}
