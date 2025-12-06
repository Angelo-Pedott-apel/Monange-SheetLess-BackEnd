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
public class UpdateGroupMemberRoleUseCase {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupPermissionService permissionService;

    public UpdateGroupMemberRoleUseCase(GroupMemberRepository groupMemberRepository,
                                        GroupPermissionService permissionService) {
        this.groupMemberRepository = groupMemberRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public GroupMember execute(UUID groupId, UUID userIdToUpdate, GroupRole newRole, UUID requestingUserId) {
        // Only admin or owner can update roles
        permissionService.validateAdminOrOwner(groupId, requestingUserId);

        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userIdToUpdate)
                .orElseThrow(() -> new GroupMemberNotFoundException(groupId, userIdToUpdate));

        // Cannot change owner role
        if (member.getRole() == GroupRole.OWNER) {
            throw new InvalidGroupOperationException("Cannot change owner role");
        }

        // Cannot assign owner role
        if (newRole == GroupRole.OWNER) {
            throw new InvalidGroupOperationException("Cannot assign owner role to member");
        }

        GroupMember updatedMember = GroupMember.builder()
                .id(member.getId())
                .groupId(member.getGroupId())
                .userId(member.getUserId())
                .role(newRole)
                .joinedAt(member.getJoinedAt())
                .build();

        return groupMemberRepository.save(updatedMember);
    }
}