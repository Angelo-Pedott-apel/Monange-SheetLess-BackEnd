package monange.budget.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Group entity (for multi-user support)
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Group {
    private UUID id;
    private String name;
    private UUID ownerUserId;
    private Instant createdAt;
    private Instant updatedAt;
}
