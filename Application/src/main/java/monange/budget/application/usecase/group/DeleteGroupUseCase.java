package monange.budget.application.usecase.group;

import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DeleteGroupUseCase {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupPermissionService permissionService;

    public DeleteGroupUseCase(GroupRepository groupRepository,
                              GroupMemberRepository groupMemberRepository,
                              GroupPermissionService permissionService) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public void execute(UUID groupId, UUID userId) {
        if (!groupRepository.findById(groupId).isPresent()) {
            throw new GroupNotFoundException(groupId);
        }

        // Only owner can delete group
        permissionService.validateOwnership(groupId, userId);

        // Delete all group members first (cascade)
        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);
        members.forEach(groupMemberRepository::delete);

        // Delete group
        groupRepository.deleteById(groupId);
    }
}