package monange.budget.domain.repository;

import monange.budget.domain.model.GroupMember;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for GroupMember entity
 */
public interface GroupMemberRepository {

    GroupMember save(GroupMember member);

    Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId);

    List<GroupMember> findByGroupId(UUID groupId);

    List<GroupMember> findByUserId(UUID userId);

    void delete(GroupMember member);

    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);
}
