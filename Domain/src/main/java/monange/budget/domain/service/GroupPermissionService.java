package monange.budget.domain.service;

import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.exception.InsufficientPermissionException;
import monange.budget.domain.model.Group;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.GroupRole;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GroupPermissionService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public GroupPermissionService(GroupRepository groupRepository,
                                  GroupMemberRepository groupMemberRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    /**         
     * Validates that user is a member of the group
     */
    public void validateMembership(UUID groupId, UUID userId) {
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new InsufficientPermissionException("User is not a member of this group");
        }
    }

    /**
     * Validates that user is the owner of the group
     */
    public void validateOwnership(UUID groupId, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));

        if (!group.getOwnerUserId().equals(userId)) {
            throw new InsufficientPermissionException("Only group owner can perform this operation");
        }
    }

    /**
     * Validates that user has admin or owner role
     */
    public void validateAdminOrOwner(UUID groupId, UUID userId) {
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new InsufficientPermissionException("User is not a member of this group"));

        if (!member.isAdminOrOwner()) {
            throw new InsufficientPermissionException("User must be admin or owner to perform this operation");
        }
    }

    /**
     * Validates that user can edit (not a viewer)
     */
    public void validateCanEdit(UUID groupId, UUID userId) {
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new InsufficientPermissionException("User is not a member of this group"));

        if (!member.canEdit()) {
            throw new InsufficientPermissionException("User does not have edit permissions");
        }
    }

    /**
     * Gets the member's role in the group
     */
    public GroupRole getUserRole(UUID groupId, UUID userId) {
        return groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .map(GroupMember::getRole)
                .orElse(null);
    }

    /**
     * Checks if user is a member without throwing exception
     */
    public boolean isMember(UUID groupId, UUID userId) {
        return groupMemberRepository.existsByGroupIdAndUserId(groupId, userId);
    }

    /**
     * Checks if user is owner without throwing exception
     */
    public boolean isOwner(UUID groupId, UUID userId) {
        return groupRepository.findById(groupId)
                .map(group -> group.getOwnerUserId().equals(userId))
                .orElse(false);
    }
}