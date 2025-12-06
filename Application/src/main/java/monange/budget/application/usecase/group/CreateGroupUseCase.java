package monange.budget.application.usecase.group;

import monange.budget.domain.model.Group;
import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.GroupRole;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.domain.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class CreateGroupUseCase {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public CreateGroupUseCase(GroupRepository groupRepository,
                              GroupMemberRepository groupMemberRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    @Transactional
    public Group execute(String name, UUID ownerUserId) {
        Group group = Group.builder()
                .name(name)
                .ownerUserId(ownerUserId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Group savedGroup = groupRepository.save(group);

        // Automatically add owner as OWNER member
        GroupMember ownerMember = GroupMember.builder()
                .groupId(savedGroup.getId())
                .userId(ownerUserId)
                .role(GroupRole.OWNER)
                .joinedAt(Instant.now())
                .build();

        groupMemberRepository.save(ownerMember);

        return savedGroup;
    }
}