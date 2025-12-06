package monange.budget.api.dto.imports;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class ImportRowResponse {
    private int rowNumber;
    private String rawLine;
    private boolean valid;
    private boolean duplicate;
    private List<String> errors;
    private Map<String, Object> parsed; // contains parsed fields (name, type, etc.)
}
