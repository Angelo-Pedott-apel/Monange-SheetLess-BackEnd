package monange.budget.application.usecase.groupmember;

import monange.budget.domain.exception.groupMember.GroupMemberNotFoundException;
import monange.budget.domain.exception.group.InvalidGroupOperationException;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.GroupRole;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RemoveGroupMemberUseCase {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupPermissionService permissionService;

    public RemoveGroupMemberUseCase(GroupMemberRepository groupMemberRepository,
                                    GroupPermissionService permissionService) {
        this.groupMemberRepository = groupMemberRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public void execute(UUID groupId, UUID userIdToRemove, UUID requestingUserId) {
        // Only admin or owner can remove members
        permissionService.validateAdminOrOwner(groupId, requestingUserId);

        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userIdToRemove)
                .orElseThrow(() -> new GroupMemberNotFoundException(groupId, userIdToRemove));

        // Cannot remove owner
        if (member.getRole() == GroupRole.OWNER) {
            throw new InvalidGroupOperationException("Cannot remove owner from group");
        }

        groupMemberRepository.delete(member);
    }
}