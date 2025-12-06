package monange.budget.api.dto.imports;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ImportPreviewResponse {
    private UUID previewId;
    private UUID groupId;
    private UUID requestedBy;
    private String filename;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private int duplicateRows;
    private List<ImportRowResponse> rows;
    private Instant createdAt;
}
