package monange.budget.application.usecase.group;

import monange.budget.domain.model.Group;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.domain.repository.GroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListUserGroupsUseCase {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public ListUserGroupsUseCase(GroupRepository groupRepository,
                                 GroupMemberRepository groupMemberRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    @Transactional(readOnly = true)
    public List<Group> execute(UUID userId) {
        // Get all group memberships for user
        List<GroupMember> memberships = groupMemberRepository.findByUserId(userId);

        // Get all groups where user is a member
        List<UUID> groupIds = memberships.stream()
                .map(GroupMember::getGroupId)
                .toList();

        return groupIds.stream()
                .map(groupRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .toList();
    }
}