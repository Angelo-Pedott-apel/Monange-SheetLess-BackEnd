package monange.budget.domain.service;

import monange.budget.domain.exception.PermissionDeniedException;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransactionPermissionService {

    private final GroupMemberRepository groupMemberRepository;

    public TransactionPermissionService(GroupMemberRepository groupMemberRepository) {
        this.groupMemberRepository = groupMemberRepository;
    }

    /**
     * Only EDITOR, ADMIN, or OWNER may edit a transaction.
     */
    public void validateCanEdit(Transaction transaction, UUID userId) {

        UUID groupId = transaction.getGroupId();

        validateEditorOrAdmin(groupId, userId);
    }

    /**
     * Uses GroupMemberRepository to check the role in the group.
     */
    public void validateEditorOrAdmin(UUID groupId, UUID userId) {

        GroupMember member = groupMemberRepository
                .findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() ->
                        new PermissionDeniedException("User is not a member of this group"));

        switch (member.getRole()) {
            case OWNER:
            case ADMIN:
            case EDITOR:
                return; // User is allowed

            default:
                throw new PermissionDeniedException(
                        "User does not have permission to edit transactions");
        }
    }
}
