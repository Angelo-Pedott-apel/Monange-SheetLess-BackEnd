package monange.budget.application.usecase.group;

import monange.budget.domain.exception.group.GroupNotFoundException;
import monange.budget.domain.model.Group;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UpdateGroupUseCase {

    private final GroupRepository groupRepository;
    private final GroupPermissionService permissionService;

    public UpdateGroupUseCase(GroupRepository groupRepository,
                              GroupPermissionService permissionService) {
        this.groupRepository = groupRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public Group execute(UUID groupId, String name, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));

        // Only admin or owner can update group
        permissionService.validateAdminOrOwner(groupId, userId);

        Group updatedGroup = Group.builder()
                .id(group.getId())
                .name(name)
                .ownerUserId(group.getOwnerUserId())
                .createdAt(group.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        return groupRepository.save(updatedGroup);
    }
}