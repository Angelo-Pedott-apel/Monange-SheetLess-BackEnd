package monange.budget.application.usecase.group;

import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.model.Group;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetGroupByIdUseCase {

    private final GroupRepository groupRepository;
    private final GroupPermissionService permissionService;

    public GetGroupByIdUseCase(GroupRepository groupRepository,
                               GroupPermissionService permissionService) {
        this.groupRepository = groupRepository;
        this.permissionService = permissionService;
    }

    @Transactional(readOnly = true)
    public Group execute(UUID groupId, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));

        // Validate user is a member
        permissionService.validateMembership(groupId, userId);

        return group;
    }
}