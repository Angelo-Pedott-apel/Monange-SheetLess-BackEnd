package monange.budget.domain.exception.groupMember;

import java.util.UUID;

public class GroupMemberNotFoundException extends RuntimeException {
    public GroupMemberNotFoundException(UUID groupId, UUID userId) {
        super("Group member not found - Group: " + groupId + ", User: " + userId);
    }
}