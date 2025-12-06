package monange.budget.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class ImportRowPreview {
    private final int rowNumber;
    private final String rawLine;
    private final boolean valid;
    private final boolean duplicate;
    private final List<String> errors;
    private final Map<String, Object> parsed;
    private final Integer installmentNumber;
    private final Integer installmentTotal;
}

