package monange.budget.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Audit log entry
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Audit {
    private UUID id;
    private String tableName;
    private UUID recordId;
    private AuditOperation operation;
    private UUID changedBy;
    private Instant changedAt;
    private String diff;  // JSON representation of changes
    private String requestId;
}
