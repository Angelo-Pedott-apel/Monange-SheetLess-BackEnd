package monange.budget.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class ImportPreview {
    private UUID previewId; // optional id if you want to store preview
    private UUID groupId;
    private UUID requestedBy;
    private String filename;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private int duplicateRows;
    private List<ImportRowPreview> rows;
    private Instant createdAt;
}

