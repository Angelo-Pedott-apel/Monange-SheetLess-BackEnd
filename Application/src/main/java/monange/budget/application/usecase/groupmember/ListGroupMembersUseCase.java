package monange.budget.application.usecase.groupmember;

import monange.budget.domain.model.GroupMember;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListGroupMembersUseCase {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupPermissionService permissionService;

    public ListGroupMembersUseCase(GroupMemberRepository groupMemberRepository,
                                   GroupPermissionService permissionService) {
        this.groupMemberRepository = groupMemberRepository;
        this.permissionService = permissionService;
    }

    @Transactional(readOnly = true)
    public List<GroupMember> execute(UUID groupId, UUID userId) {
        // Validate user is a member
        permissionService.validateMembership(groupId, userId);

        return groupMemberRepository.findByGroupId(groupId);
    }
}
