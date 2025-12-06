package monange.budget.application.usecase.groupmember;

import monange.budget.domain.exception.groupMember.DuplicateGroupMemberException;
import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.exception.group.InvalidGroupOperationException;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.GroupRole;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AddGroupMemberUseCase {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupRepository groupRepository;
    private final GroupPermissionService permissionService;

    public AddGroupMemberUseCase(GroupMemberRepository groupMemberRepository,
                                 GroupRepository groupRepository,
                                 GroupPermissionService permissionService) {
        this.groupMemberRepository = groupMemberRepository;
        this.groupRepository = groupRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public GroupMember execute(UUID groupId, UUID userIdToAdd, GroupRole role, UUID requestingUserId) {
        // Validate group exists
        if (!groupRepository.findById(groupId).isPresent()) {
            throw new GroupNotFoundException(groupId);
        }

        // Only admin or owner can add members
        permissionService.validateAdminOrOwner(groupId, requestingUserId);

        // Check if user is already a member
        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, userIdToAdd)) {
            throw new DuplicateGroupMemberException(groupId, userIdToAdd);
        }

        // Cannot add another owner
        if (role == GroupRole.OWNER) {
            throw new InvalidGroupOperationException("Cannot add another owner to the group");
        }

        GroupMember member = GroupMember.builder()
                .groupId(groupId)
                .userId(userIdToAdd)
                .role(role)
                .joinedAt(Instant.now())
                .build();

        return groupMemberRepository.save(member);
    }
}