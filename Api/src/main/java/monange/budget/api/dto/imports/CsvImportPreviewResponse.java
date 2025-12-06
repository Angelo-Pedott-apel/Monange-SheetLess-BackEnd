package monange.budget.api.dto.imports;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CsvImportPreviewResponse {
    private UUID previewId;
    private UUID groupId;
    private UUID requestedBy;
    private String filename;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private int duplicateRows;
    private List<CsvImportRowResponse> rows;
    private Instant createdAt;
}

