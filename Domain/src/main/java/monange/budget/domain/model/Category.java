package monange.budget.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Category entity
 */
@Getter
@Builder(toBuilder=true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Category {
    private UUID id;
    private UUID groupId;
    private String name;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        if (groupId == null) {
            throw new IllegalArgumentException("Group ID is required");
        }
    }
}
