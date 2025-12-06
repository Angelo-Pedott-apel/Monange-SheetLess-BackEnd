package monange.budget.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Group member association
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupMember {
    private Long id;
    private UUID groupId;
    private UUID userId;
    private GroupRole role;
    private Instant joinedAt;

    public boolean isOwner() {
        return role == GroupRole.OWNER;
    }

    public boolean isAdminOrOwner() {
        return role == GroupRole.ADMIN || role == GroupRole.OWNER;
    }

    public boolean canEdit() {
        return role != GroupRole.VIEWER;
    }
}
