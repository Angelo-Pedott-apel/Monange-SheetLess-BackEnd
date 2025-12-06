package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.GroupMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaGroupMemberRepository extends JpaRepository<GroupMemberEntity, UUID> {

    Optional<GroupMemberEntity> findByGroupIdAndUserId(UUID groupId, UUID userId);

    List<GroupMemberEntity> findByGroupId(UUID groupId);

    List<GroupMemberEntity> findByUserId(UUID userId);

    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);

    void deleteById(Long id);
}

