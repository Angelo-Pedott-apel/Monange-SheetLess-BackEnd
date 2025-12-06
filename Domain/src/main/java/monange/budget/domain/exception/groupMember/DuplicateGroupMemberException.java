package monange.budget.domain.exception.groupMember;

import java.util.UUID;

public class DuplicateGroupMemberException extends RuntimeException {
    public DuplicateGroupMemberException(UUID groupId, UUID userId) {
        super("User already member of group - Group: " + groupId + ", User: " + userId);
    }
}